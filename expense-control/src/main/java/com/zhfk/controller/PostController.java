package com.zhfk.controller;

import com.zhfk.entity.Post;
import com.zhfk.service.PostService;
import com.zhfk.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/post")
public class PostController {

    @Autowired
    private PostService postService;

    @GetMapping("/list")
    public Result<List<Post>> list() {
        return Result.success(postService.list());
    }

    @PostMapping("/create")
    public Result<Boolean> create(@RequestBody Post post) {
        return Result.success(postService.save(post));
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody Post post) {
        return Result.success(postService.updateById(post));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(postService.removeById(id));
    }
}
