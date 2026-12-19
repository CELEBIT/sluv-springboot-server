package com.sluv.admin.management;

import com.sluv.admin.review.ReviewContextService;
import com.sluv.domain.brand.entity.Brand;
import com.sluv.domain.celeb.entity.*;
import com.sluv.domain.user.entity.User;
import com.sluv.domain.user.enums.UserStatus;
import com.sluv.domain.auth.enums.SnsType;
import com.sluv.domain.item.entity.*;
import com.sluv.domain.question.entity.*;
import com.sluv.domain.comment.entity.Comment;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties={"spring.jpa.hibernate.ddl-auto=create-drop"})
@ContextConfiguration(classes=ManagementPersistenceTest.Config.class)
class ManagementPersistenceTest {
    @SpringBootConfiguration
    @org.springframework.boot.autoconfigure.EnableAutoConfiguration
    @EntityScan("com.sluv.domain")
    @Import({ManagementService.class,ReviewContextService.class})
    static class Config {}
    @Autowired TestEntityManager em;
    @Autowired ManagementService service;
    User user(String name){return em.persist(User.builder().nickname(name).email(name+"@test.example").snsType(SnsType.ETC).userStatus(UserStatus.ACTIVE).build());}
    void update(String kind,long id,String key,String value){var original=service.detail(kind,id);var result=service.edit(kind,id,new ManagementService.EditRequest(original.version(),Map.of(key,value)));assertThat(result.fields().get(key)).isEqualTo(value);assertThat(result.version()).isNotEqualTo(original.version());}
    @Test void allSixResourceTypesCanBeReadAndEditedWithoutLosingRelations() {
        User author=user("author");
        Brand brand=em.persist(Brand.of("브랜드","Brand",null));
        CelebCategory category=em.persist(CelebCategory.builder().name("배우").build());
        Celeb celeb=em.persist(Celeb.of("셀럽","Celeb",category,null));
        ItemCategory itemCategory=em.persist(ItemCategory.builder().name("상의").build());
        Item item=em.persist(Item.builder().user(author).brand(brand).celeb(celeb).category(itemCategory).name("아이템").price(1000).build());
        QuestionFind question=em.persist(QuestionFind.toEntity(author,null,"질문","원본 본문",celeb,null));
        Comment comment=em.persist(Comment.toEntity(author,question,"댓글"));em.flush();
        update("brand",brand.getId(),"krName","수정 브랜드");
        update("celeb",celeb.getId(),"krName","수정 셀럽");
        update("member",author.getId(),"nickname","changed");
        update("item",item.getId(),"price","2500");
        update("question",question.getId(),"content","수정 본문");
        update("comment",comment.getId(),"content","수정 댓글");
        em.flush();em.clear();
        assertThat(em.find(Item.class,item.getId()).getBrand().getId()).isEqualTo(brand.getId());
        assertThat(em.find(Comment.class,comment.getId()).getQuestion().getId()).isEqualTo(question.getId());
        assertThat(service.detail("comment",comment.getId()).source().highlightedComment()).isEqualTo("수정 댓글");
    }
    @Test void listSupportsSearchStatusAndAccuratePagination() {
        User author=user("author");
        em.persist(QuestionFind.toEntity(author,null,"검색 대상 첫번째","본문",null,null));
        var blocked=QuestionFind.toEntity(author,null,"검색 대상 두번째","본문",null,null,com.sluv.domain.question.enums.QuestionStatus.BLOCKED);em.persist(blocked);em.flush();
        var result=service.list("question","검색 대상","BLOCKED",0,1);
        assertThat(result.totalElements()).isEqualTo(1);assertThat(result.hasNext()).isFalse();assertThat(result.content().get(0).id()).isEqualTo(blocked.getId());
        assertThat(service.list("question","없는 검색어",null,0,20).content()).isEmpty();
    }
    @Test void staleVersionUnknownFieldsAndSelfParentAreRejected() {
        Brand brand=em.persist(Brand.of("기존","Original",null));em.flush();
        var before=service.detail("brand",brand.getId());
        service.edit("brand",brand.getId(),new ManagementService.EditRequest(before.version(),Map.of("krName","수정")));
        assertThatThrownBy(()->service.edit("brand",brand.getId(),new ManagementService.EditRequest(before.version(),Map.of("krName","덮어쓰기")))).isInstanceOfSatisfying(ResponseStatusException.class,error->assertThat(error.getStatusCode().value()).isEqualTo(409));
        var current=service.detail("brand",brand.getId());
        assertThatThrownBy(()->service.edit("brand",brand.getId(),new ManagementService.EditRequest(current.version(),Map.of("id","999")))).isInstanceOf(ResponseStatusException.class);
        var category=em.persist(CelebCategory.builder().name("그룹").build());var celeb=em.persist(Celeb.of("셀럽","Celeb",category,null));em.flush();var detail=service.detail("celeb",celeb.getId());
        assertThatThrownBy(()->service.edit("celeb",celeb.getId(),new ManagementService.EditRequest(detail.version(),Map.of("parentId",celeb.getId().toString())))).isInstanceOf(ResponseStatusException.class);
    }
}
