package com.yjwts.notice;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeService(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    public List<Notice> getList(int page, int size) {
        return noticeMapper.selectList(page * size, size);
    }

    public long getTotal() {
        return noticeMapper.count();
    }

    public Notice getById(Long id) {
        return noticeMapper.selectById(id)
                .orElseThrow(() -> new IllegalArgumentException("공지가 없습니다: " + id));
    }
}
