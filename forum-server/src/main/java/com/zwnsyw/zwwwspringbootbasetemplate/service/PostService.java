package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostAttachmentVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostDetailVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostVO;

import java.util.List;

public interface PostService extends IService<Post> {

    IPage<?> pageQuery(PostQueryDTO dto);

    PostDetailVO getDetailVO(Long id);

    Long add(PostAddDTO dto);

    void update(PostUpdateDTO dto);

    void delete(Long id);

    void adminDelete(Long id);

    void updateStatus(Long id, String status);

    void setFeatured(Long id, Integer isFeatured);

    void setTop(Long id, Integer isTop);

    void incrementViewCount(Long id);

    List<PostVO> getUserDrafts(Long userId);

    void publishDraft(Long id);

    List<PostAttachmentVO> getAttachments(Long postId);

    void deleteAttachment(Long attachmentId);

    Long addAttachment(Long postId, String fileName, String fileUrl, Long fileSize, String fileType);
}
