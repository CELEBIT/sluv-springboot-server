package com.sluv.admin.management;

import com.sluv.admin.review.*;
import com.sluv.domain.brand.entity.Brand;
import com.sluv.domain.celeb.entity.*;
import com.sluv.domain.celeb.enums.CelebStatus;
import com.sluv.domain.user.entity.User;
import com.sluv.domain.user.enums.UserStatus;
import com.sluv.domain.item.entity.*;
import com.sluv.domain.item.enums.ItemStatus;
import com.sluv.domain.question.entity.Question;
import com.sluv.domain.question.enums.QuestionStatus;
import com.sluv.domain.comment.entity.Comment;
import com.sluv.domain.comment.enums.CommentStatus;
import jakarta.persistence.*;
import java.util.*;
import java.time.LocalDateTime;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class ManagementService {
    private final EntityManager em;
    private final ReviewContextService contexts;
    public record Row(long id,String title,String status,String authorName,LocalDateTime createdAt) {}
    public record Listing(List<Row> content,int page,boolean hasNext,long totalElements) {}
    public record Detail(long id,Map<String,String> fields,String version,ReviewSource source) {}
    public record EditRequest(String version,Map<String,String> fields) {}
    private record Spec(Class<?> type,String title,String status,String author) {}
    private Spec spec(String kind) {
        return switch(kind) {
            case "celeb" -> new Spec(Celeb.class,"celebNameKr","celebStatus",null);
            case "brand" -> new Spec(Brand.class,"brandKr",null,null);
            case "member" -> new Spec(User.class,"nickname","userStatus",null);
            case "item" -> new Spec(Item.class,"name","itemStatus","user.nickname");
            case "question" -> new Spec(Question.class,"title","questionStatus","user.nickname");
            case "comment" -> new Spec(Comment.class,"content","commentStatus","user.nickname");
            default -> throw invalid("지원하지 않는 관리 대상입니다.");
        };
    }
    public Listing list(String kind,String keyword,String status,int page,int size) {
        Spec spec=spec(kind);
        if(page<0||size<1||size>50||(long)page*size>Integer.MAX_VALUE)throw invalid("페이지 범위를 확인해주세요.");
        String from=" from "+spec.type().getSimpleName()+" s";
        List<String> conditions=new ArrayList<>();Map<String,Object> params=new HashMap<>();
        if(keyword!=null&&!keyword.isBlank()) {
            String condition="lower(s."+spec.title()+") like :keyword escape '!'";
            if(kind.equals("celeb"))condition="("+condition+" or lower(s.celebNameEn) like :keyword escape '!')";
            if(kind.equals("brand"))condition="("+condition+" or lower(s.brandEn) like :keyword escape '!')";
            conditions.add(condition);params.put("keyword","%"+keyword.trim().toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_")+"%");
        }
        if(status!=null&&!status.isBlank()) {
            if(spec.status()==null)throw invalid("상태 필터를 지원하지 않습니다.");
            conditions.add("s."+spec.status()+" = :status");params.put("status",status(kind,status));
        }
        if(!conditions.isEmpty())from+=" where "+String.join(" and ",conditions);
        var count=em.createQuery("select count(s)"+from,Long.class);params.forEach(count::setParameter);long total=count.getSingleResult();
        var query=em.createQuery("select s"+from+" order by s.createdAt desc,s.id desc");params.forEach(query::setParameter);
        List<?> rows=query.setFirstResult(page*size).setMaxResults(size).getResultList();
        return new Listing(rows.stream().map(this::row).toList(),page,((long)page+1)*size<total,total);
    }
    public Detail detail(String kind,long id) {return detail(kind,require(kind,id,false));}
    @Transactional
    public Detail edit(String kind,long id,EditRequest request) {
        Object entity=require(kind,id,true);Detail before=detail(kind,entity);
        if(request==null||request.fields()==null||request.version()==null)throw invalid("수정 정보를 확인해주세요.");
        if(!before.version().equals(request.version()))throw new ResponseStatusException(HttpStatus.CONFLICT,"다른 변경이 먼저 반영되었습니다. 최신 정보를 다시 불러와주세요.");
        if(!before.fields().keySet().containsAll(request.fields().keySet()))throw invalid("수정할 수 없는 항목이 포함되어 있습니다.");
        Map<String,String> f=new LinkedHashMap<>(before.fields());request.fields().forEach((key,value)->f.put(key,value==null?"":value));
        switch(kind) {
            case "celeb" -> {
                Celeb celeb=(Celeb)entity;Celeb parent=optional(Celeb.class,f.get("parentId"));
                Set<Long> visited=new HashSet<>();for(Celeb current=parent;current!=null;current=current.getParent())if(current.getId().equals(celeb.getId())||!visited.add(current.getId()))throw invalid("그룹 연결이 순환할 수 없습니다.");
                CelebCategory category=requiredRelation(CelebCategory.class,f.get("categoryId"));
                celeb.adminEdit(required(f,"krName",255),required(f,"enName",255),category,parent,(CelebStatus)status(kind,f.get("status")));
            }
            case "brand" -> ((Brand)entity).adminEdit(required(f,"krName",300),required(f,"enName",300),url(f.get("imageUrl")));
            case "member" -> {
                User user=(User)entity;String nickname=required(f,"nickname",45);
                long duplicates=em.createQuery("select count(u) from User u where u.nickname = :name and u.id <> :id",Long.class).setParameter("name",nickname).setParameter("id",id).getSingleResult();
                if(duplicates>0)throw invalid("이미 사용 중인 닉네임입니다.");
                user.adminEdit(nickname,url(f.get("profileImgUrl")),(UserStatus)status(kind,f.get("status")));
            }
            case "item" -> {
                int price;try{price=Integer.parseInt(f.get("price"));}catch(Exception error){throw invalid("가격은 0 이상의 정수로 입력해주세요.");}if(price<0)throw invalid("가격은 0 이상의 정수로 입력해주세요.");
                ((Item)entity).adminEdit(required(f,"name",100),price,text(f,"color",45),text(f,"whereDiscovery",100),text(f,"additionalInfo",20000),text(f,"infoSource",20000),(ItemStatus)status(kind,f.get("status")));
            }
            case "question" -> ((Question)entity).adminEdit(required(f,"title",255),text(f,"content",1001),(QuestionStatus)status(kind,f.get("status")));
            case "comment" -> ((Comment)entity).adminEdit(required(f,"content",1001),(CommentStatus)status(kind,f.get("status")));
        }
        em.flush();return detail(kind,entity);
    }
    private Detail detail(String kind,Object entity) {
        Map<String,String> f=new LinkedHashMap<>();ReviewSource source;Row row=row(entity);
        switch(kind) {
            case "celeb" -> {Celeb c=(Celeb)entity;put(f,"krName",c.getCelebNameKr());put(f,"enName",c.getCelebNameEn());put(f,"categoryId",c.getCelebCategory().getId());put(f,"parentId",c.getParent()==null?null:c.getParent().getId());put(f,"status",c.getCelebStatus());Map<String,String> metadata=new LinkedHashMap<>();metadata.put("영문 이름",c.getCelebNameEn());metadata.put("카테고리",c.getCelebCategory().getName());metadata.put("그룹",c.getParent()==null?"없음":c.getParent().getCelebNameKr());source=new ReviewSource("CELEB",c.getId(),c.getCelebNameKr(),null,null,null,row.status(),row.createdAt(),List.of(),metadata,List.of());}
            case "brand" -> {Brand b=(Brand)entity;put(f,"krName",b.getBrandKr());put(f,"enName",b.getBrandEn());put(f,"imageUrl",b.getBrandImgUrl());source=new ReviewSource("BRAND",b.getId(),b.getBrandKr(),null,null,null,"ACTIVE",b.getCreatedAt(),b.getBrandImgUrl()==null||b.getBrandImgUrl().isBlank()?List.of():List.of(b.getBrandImgUrl()),Map.of("영문 이름",b.getBrandEn()),List.of());}
            case "member" -> {User u=(User)entity;put(f,"nickname",u.getNickname());put(f,"profileImgUrl",u.getProfileImgUrl());put(f,"status",u.getUserStatus());source=new ReviewSource("PROFILE",u.getId(),u.getNickname(),null,u.getId(),u.getNickname(),row.status(),u.getCreatedAt(),u.getProfileImgUrl()==null||u.getProfileImgUrl().isBlank()?List.of():List.of(u.getProfileImgUrl()),Map.of("회원 ID",u.getId().toString()),List.of());}
            case "item" -> {Item i=(Item)entity;put(f,"name",i.getName());put(f,"price",i.getPrice());put(f,"color",i.getColor());put(f,"whereDiscovery",i.getWhereDiscovery());put(f,"additionalInfo",i.getAdditionalInfo());put(f,"infoSource",i.getInfoSource());put(f,"status",i.getItemStatus());source=contexts.managedSource(kind,row.id());}
            case "question" -> {Question q=(Question)entity;put(f,"title",q.getTitle());put(f,"content",q.getContent());put(f,"status",q.getQuestionStatus());source=contexts.managedSource(kind,row.id());}
            case "comment" -> {Comment c=(Comment)entity;put(f,"content",c.getContent());put(f,"status",c.getCommentStatus());source=contexts.managedSource(kind,row.id());}
            default -> throw invalid("지원하지 않는 관리 대상입니다.");
        }
        return new Detail(row.id(),f,version(f),source);
    }
    private Row row(Object object) {
        if(object instanceof Celeb c)return new Row(c.getId(),c.getCelebNameKr(),c.getCelebStatus().name(),null,c.getCreatedAt());
        if(object instanceof Brand b)return new Row(b.getId(),b.getBrandKr(),"ACTIVE",null,b.getCreatedAt());
        if(object instanceof User u)return new Row(u.getId(),u.getNickname(),u.getUserStatus().name(),null,u.getCreatedAt());
        if(object instanceof Item i)return new Row(i.getId(),i.getName(),i.getItemStatus().name(),i.getUser().getNickname(),i.getCreatedAt());
        if(object instanceof Question q)return new Row(q.getId(),q.getTitle(),q.getQuestionStatus().name(),q.getUser().getNickname(),q.getCreatedAt());
        Comment c=(Comment)object;return new Row(c.getId(),c.getContent(),c.getCommentStatus().name(),c.getUser().getNickname(),c.getCreatedAt());
    }
    private Object require(String kind,long id,boolean lock){if(id<1)throw invalid("ID를 확인해주세요.");Object entity=lock?em.find(spec(kind).type(),id,LockModeType.PESSIMISTIC_WRITE):em.find(spec(kind).type(),id);if(entity==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"대상을 찾을 수 없습니다.");return entity;}
    private <T> T optional(Class<T> type,String id){if(id==null||id.isBlank())return null;try{long value=Long.parseLong(id);if(value<1)throw invalid("연결 정보를 확인해주세요.");T result=em.find(type,value);if(result==null)throw invalid("연결할 대상을 찾을 수 없습니다.");return result;}catch(NumberFormatException error){throw invalid("연결 정보를 확인해주세요.");}}
    private <T> T requiredRelation(Class<T> type,String id){T value=optional(type,id);if(value==null)throw invalid("카테고리를 선택해주세요.");return value;}
    private Object status(String kind,String value){try{return switch(kind){case "celeb"->CelebStatus.valueOf(value);case "member"->UserStatus.valueOf(value);case "item"->ItemStatus.valueOf(value);case "question"->QuestionStatus.valueOf(value);case "comment"->CommentStatus.valueOf(value);default->throw invalid("상태를 변경할 수 없습니다.");};}catch(IllegalArgumentException|NullPointerException error){throw invalid("상태를 확인해주세요.");}}
    private void put(Map<String,String> f,String key,Object value){f.put(key,value==null?"":value.toString());}
    private String required(Map<String,String> f,String key,int max){String value=text(f,key,max).trim();if(value.isEmpty())throw invalid("필수 항목을 입력해주세요.");return value;}
    private String text(Map<String,String> f,String key,int max){String value=f.getOrDefault(key,"");if(value.length()>max)throw invalid("입력 길이를 초과했습니다.");return value;}
    private String url(String value){if(value==null||value.isBlank())return null;try{URI uri=URI.create(value);if(!Set.of("http","https").contains(uri.getScheme())||uri.getHost()==null)throw invalid("이미지 URL을 확인해주세요.");return value;}catch(IllegalArgumentException error){throw invalid("이미지 URL을 확인해주세요.");}}
    private String version(Map<String,String> fields){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(fields.entrySet().stream().map(e->e.getKey().length()+":"+e.getKey()+e.getValue().length()+":"+e.getValue()).collect(java.util.stream.Collectors.joining()).getBytes(StandardCharsets.UTF_8)));}catch(Exception error){throw new IllegalStateException(error);}}
    private ResponseStatusException invalid(String message){return new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
}
