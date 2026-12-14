package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class CommentDto {
    private Integer id;
    private Integer parentId;
    private Integer userId;
    private String userName;
    private String userInitial;
    private String commentText;
    private String createdAtFormatted;
    private boolean edited;
    private List<CommentDto> replies = new ArrayList<>();
}