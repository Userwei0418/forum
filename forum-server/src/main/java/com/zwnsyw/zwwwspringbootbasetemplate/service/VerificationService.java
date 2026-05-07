package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationApplyDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationReviewDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.VerificationRequestVO;

public interface VerificationService {

    void apply(Long userId, VerificationApplyDTO dto);

    VerificationRequestVO getMyRequest(Long userId);

    IPage<VerificationRequestVO> pageQuery(int page, int pageSize, String status);

    void review(VerificationReviewDTO dto, Long reviewerId);
}
