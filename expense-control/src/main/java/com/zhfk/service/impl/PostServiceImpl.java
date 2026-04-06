package com.zhfk.service.impl;

import com.zhfk.entity.Post;
import com.zhfk.mapper.PostMapper;
import com.zhfk.service.PostService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {
}
