package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserLike;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserFavorite;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostVO;

import java.util.List;

public interface InteractionService extends IService<UserLike> {

    boolean toggleLike(Long userId, Long targetId, String targetType);

    boolean isLiked(Long userId, Long targetId, String targetType);

    boolean toggleFavorite(Long userId, Long postId);

    boolean isFavorited(Long userId, Long postId);

    List<PostVO> getFavoritePosts(Long userId, int page, int pageSize);
}
