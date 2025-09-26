package uz.pdp.resttemplate2.service;

import uz.pdp.resttemplate2.dto.Comment;
import uz.pdp.resttemplate2.dto.CommentCreateDTO;
import uz.pdp.resttemplate2.dto.PostCreatorDto;
import uz.pdp.resttemplate2.dto.PostResponseDto;

import java.util.List;

public interface PostService {
    void create(PostCreatorDto dto);
    PostResponseDto getById(Integer id);

    void saveComments(List<CommentCreateDTO> dtos);

    List<Comment> getCommentsByPostId(Integer postId);
}
