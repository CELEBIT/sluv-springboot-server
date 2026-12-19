package com.sluv.admin.review;

import com.sluv.domain.item.entity.*;
import com.sluv.domain.celeb.entity.InterestedCeleb;
import com.sluv.domain.question.entity.*;
import com.sluv.domain.comment.entity.CommentReport;
import com.sluv.domain.user.entity.UserReport;
import jakarta.persistence.EntityManager;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewContextService {
    private final EntityManager em;
    public record ContextPage(List<ReviewSource> content, int page, boolean hasNext, long totalElements, String notice) {}
    private record Group(String entity, String predicate) {}

    public ContextPage catalog(String kind, long id, int page, int size) {
        validate(page, size);
        boolean celeb = switch (kind) { case "celeb" -> true; case "brand" -> false; default -> throw badRequest(); };
        String field = celeb ? "newCeleb" : "newBrand";
        // Fixed group order and stable ID ordering keep pagination deterministic across source types.
        List<Group> groups = new ArrayList<>();
        groups.add(new Group("Item", "s." + field + ".id = :id"));
        if (celeb) groups.add(new Group("QuestionFind", "s.newCeleb.id = :id"));
        groups.add(new Group("TempItem", "s." + field + ".id = :id"));
        if (celeb) groups.add(new Group("InterestedCeleb", "s.newCeleb.id = :id"));
        long total = 0;
        long skip = (long) page * size;
        List<ReviewSource> content = new ArrayList<>();
        for (Group group : groups) {
            String from = " from " + group.entity() + " s where " + group.predicate();
            long count = em.createQuery("select count(s)" + from, Long.class).setParameter("id", id).getSingleResult();
            total += count;
            if (skip >= count) { skip -= count; continue; }
            int remaining = size - content.size();
            if (remaining > 0) {
                var rows = em.createQuery("select s" + from + " order by s.createdAt desc, s.id desc")
                        .setParameter("id", id).setFirstResult((int) skip).setMaxResults(remaining).getResultList();
                for (Object row : rows) content.add(source(row));
            }
            skip = 0;
        }
        return new ContextPage(content, page, (long) (page + 1) * size < total, total,
                celeb ? "현재 연결된 게시글·임시저장 글과 관심셀럽 선택 정보입니다. 최초 신청 글 및 회원가입/마이페이지 중 선택 경로를 구분하는 기록은 없습니다."
                        : "현재 이 요청에 연결된 글입니다. 최초 신청 글을 별도로 기록한 정보는 아니며, 임시저장 글도 포함됩니다.");
    }

    public ContextPage report(String kind, long id) {
        if (id < 1) throw badRequest();
        ReviewSource source = switch (kind) {
            case "item" -> item(require(ItemReport.class, id).getItem());
            case "question" -> question(require(QuestionReport.class, id).getQuestion());
            case "comment" -> {
                var comment = require(CommentReport.class, id).getComment();
                var parent = question(comment.getQuestion());
                yield new ReviewSource(parent.type(), parent.id(), parent.title(), parent.content(), parent.authorId(),
                        parent.authorName(), parent.status(), parent.createdAt(), parent.images(), parent.metadata(), parent.links(),
                        comment.getId(), comment.getContent(), comment.getUser().getNickname(),
                        comment.getParent() == null ? null : comment.getParent().getContent());
            }
            case "user" -> {
                var user = require(UserReport.class, id).getReported();
                yield new ReviewSource("PROFILE", user.getId(), user.getNickname(), null, user.getId(), user.getNickname(),
                        user.getUserStatus().name(), null, user.getProfileImgUrl() == null ? List.of() : List.of(user.getProfileImgUrl()),
                        Map.of("회원 상태", user.getUserStatus().name()), List.of());
            }
            default -> throw badRequest();
        };
        return new ContextPage(List.of(source), 0, false, 1,
                kind.equals("user") ? "회원 신고에는 게시글 출처가 저장되어 있지 않습니다. 대상 회원의 프로필을 표시합니다." : "원본의 현재 상태입니다. 신고 접수 당시의 스냅샷은 아닙니다.");
    }

    public ReviewSource managedSource(String kind,long id) {
        return switch(kind) {
            case "item" -> item(require(Item.class,id));
            case "question" -> question(require(Question.class,id));
            case "comment" -> {
                var comment=require(com.sluv.domain.comment.entity.Comment.class,id);
                var parent=question(comment.getQuestion());
                yield new ReviewSource(parent.type(),parent.id(),parent.title(),parent.content(),parent.authorId(),parent.authorName(),parent.status(),parent.createdAt(),parent.images(),parent.metadata(),parent.links(),comment.getId(),comment.getContent(),comment.getUser().getNickname(),comment.getParent()==null?null:comment.getParent().getContent());
            }
            default -> throw badRequest();
        };
    }
    private ReviewSource source(Object row) {
        if (row instanceof InterestedCeleb interest) return interest(interest);
        if (row instanceof Item item) return item(item);
        if (row instanceof Question question) return question(question);
        return draft((TempItem) row);
    }
    private ReviewSource interest(InterestedCeleb interest) {
        var user = interest.getUser();
        Map<String, String> details = new LinkedHashMap<>();
        add(details, "요청 셀럽", interest.getNewCeleb() == null ? null : interest.getNewCeleb().getCelebName());
        add(details, "선택 회원", user.getNickname() + " (#" + user.getId() + ")");
        add(details, "설정 가능한 위치", "회원가입 / 마이페이지");
        add(details, "선택 경로", "구분 기록 없음");
        return new ReviewSource("INTEREST", interest.getId(), user.getNickname() + "님의 관심셀럽",
                "이 회원이 해당 뉴셀럽을 관심셀럽으로 선택했습니다. 게시글 없이 관심셀럽 설정에서 생성된 요청일 수도 있습니다.",
                user.getId(), user.getNickname(), user.getUserStatus().name(), interest.getCreatedAt(),
                List.of(), details, List.of());
    }
    private ReviewSource item(Item item) {
        Map<String, String> details = new LinkedHashMap<>();
        add(details, "브랜드", item.getBrand() != null ? item.getBrand().getBrandKr() : item.getNewBrand() != null ? item.getNewBrand().getBrandName() : null);
        add(details, "셀럽", item.getCeleb() != null ? item.getCeleb().getCelebNameKr() : item.getNewCeleb() != null ? item.getNewCeleb().getCelebName() : null);
        add(details, "카테고리", item.getCategory() == null ? null : item.getCategory().getName());
        add(details, "가격", item.getPrice() + "원"); add(details, "색상", item.getColor());
        add(details, "발견 장소", item.getWhereDiscovery()); add(details, "발견 시각", item.getWhenDiscovery());
        add(details, "정보 출처", item.getInfoSource());
        var images = em.createQuery("select i.itemImgUrl from ItemImg i where i.item.id = :id order by i.sortOrder, i.id", String.class)
                .setParameter("id", item.getId()).getResultList();
        var links = em.createQuery("select l from ItemLink l where l.item.id = :id order by l.id", ItemLink.class)
                .setParameter("id", item.getId()).getResultList().stream().map(l -> new ReviewSource.SourceLink(l.getLinkName(), l.getItemLinkUrl())).toList();
        return new ReviewSource("ITEM", item.getId(), item.getName(), item.getAdditionalInfo(), item.getUser().getId(),
                item.getUser().getNickname(), item.getItemStatus().name(), item.getCreatedAt(), images, details, links);
    }
    private ReviewSource draft(TempItem item) {
        Map<String, String> details = new LinkedHashMap<>();
        add(details, "브랜드", item.getBrand() != null ? item.getBrand().getBrandKr() : item.getNewBrand() != null ? item.getNewBrand().getBrandName() : null);
        add(details, "셀럽", item.getCeleb() != null ? item.getCeleb().getCelebNameKr() : item.getNewCeleb() != null ? item.getNewCeleb().getCelebName() : null);
        add(details, "가격", item.getPrice() == null ? null : item.getPrice() + "원");
        add(details, "발견 장소", item.getWhereDiscovery()); add(details, "정보 출처", item.getInfoSource());
        var images = em.createQuery("select i.tempItemImgUrl from TempItemImg i where i.tempItem.id = :id order by i.sortOrder, i.id", String.class)
                .setParameter("id", item.getId()).getResultList();
        return new ReviewSource("DRAFT", item.getId(), item.getName(), item.getAdditionalInfo(), item.getUser().getId(),
                item.getUser().getNickname(), item.getItemStatus().name(), item.getCreatedAt(), images, details, List.of());
    }
    private ReviewSource question(Question question) {
        Map<String, String> details = new LinkedHashMap<>();
        if (question instanceof QuestionFind find) add(details, "셀럽", find.getCeleb() != null ? find.getCeleb().getCelebNameKr() : find.getNewCeleb() != null ? find.getNewCeleb().getCelebName() : null);
        var images = em.createQuery("select i.imgUrl from QuestionImg i where i.question.id = :id order by i.sortOrder, i.id", String.class)
                .setParameter("id", question.getId()).getResultList();
        var linked = em.createQuery("select i from QuestionItem i where i.question.id = :id order by i.sortOrder, i.id", QuestionItem.class)
                .setParameter("id", question.getId()).getResultList();
        List<String> allImages = new ArrayList<>(images);
        for (var reference : linked) {
            add(details, "연결 아이템 #" + reference.getItem().getId(), reference.getItem().getName());
            allImages.addAll(em.createQuery("select i.itemImgUrl from ItemImg i where i.item.id = :id order by i.sortOrder, i.id", String.class)
                    .setParameter("id", reference.getItem().getId()).getResultList());
        }
        return new ReviewSource("QUESTION", question.getId(), question.getTitle(), question.getContent(), question.getUser().getId(),
                question.getUser().getNickname(), question.getQuestionStatus().name(), question.getCreatedAt(), allImages, details, List.of());
    }
    private void add(Map<String, String> map, String key, Object value) { if (value != null && !value.toString().isBlank()) map.put(key, value.toString()); }
    private <T> T require(Class<T> type, long id) {
        T entity = em.find(type, id);
        if (entity == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다.");
        return entity;
    }
    private void validate(int page, int size) { if (page < 0 || size < 1 || size > 20 || (long) page * size > Integer.MAX_VALUE) throw badRequest(); }
    private ResponseStatusException badRequest() { return new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 조건이 올바르지 않습니다."); }
}
