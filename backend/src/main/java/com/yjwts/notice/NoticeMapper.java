package com.yjwts.notice;

import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import  org.apache.ibatis.annotations.Param;

@Mapper
public interface NoticeMapper {
    List<Notice> selectList(@Param("offset") int offset, @Param("size") int size);
    long count();
    Optional<Notice> selectById(@Param("id") Long id);
}
