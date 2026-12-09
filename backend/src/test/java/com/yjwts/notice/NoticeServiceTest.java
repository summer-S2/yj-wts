package com.yjwts.notice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NoticeServiceTest {

    @Autowired
    NoticeService noticeService;

    @Test
    void 목록을_최신순으로_가져온다() {
        var list = noticeService.getList(0, 10);
        assertThat(list).hasSize(3);
        assertThat(list.get(0).title()).isEqualTo("이용 가이드");
    }

    @Test
    void id로_하나를_가져온다() {
        var first = noticeService.getList(0, 1).get(0);   // 목록에서 하나 꺼내서
        var notice = noticeService.getById(first.id());    // 그 id로 다시 조회
        assertThat(notice.title()).isEqualTo(first.title());
    }
}