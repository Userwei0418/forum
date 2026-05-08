package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAdminQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CommentVO;

import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentUpdateDTO;

import java.util.List;

public interface CommentService extends IService<Comment> {

    PageResult<CommentVO> pageQuery(CommentQueryDTO dto);

    Long add(CommentAddDTO dto);

    void update(CommentUpdateDTO dto);

    void delete(Long id);

    void adminDelete(Long id);

    IPage<Comment> adminPageQuery(CommentAdminQueryDTO dto);

    void adminBatchDelete(List<Long> ids);
}
