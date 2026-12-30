package com.ruoyi.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.cms.domain.CmsFriendLink;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2020-10-21
 */
public interface CmsFriendLinkMapper extends BaseMapper<CmsFriendLink> {

    List<CmsFriendLink> selectFriendLinkList(CmsFriendLink cmsFriendLink);
}
