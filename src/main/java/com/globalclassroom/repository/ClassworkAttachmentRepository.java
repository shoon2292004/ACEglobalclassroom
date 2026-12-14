package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassworkAttachment;
import java.util.List;
import java.util.Optional;

public interface ClassworkAttachmentRepository {
    ClassworkAttachment save(ClassworkAttachment attachment);
    List<ClassworkAttachment> findByAssignmentId(Integer assignmentId);
    List<ClassworkAttachment> findByMaterialId(Integer materialId);
    Optional<ClassworkAttachment> findByIdWithParents(Integer attachmentId);
    Optional<ClassworkAttachment> findByIdAndAssignmentId(Integer attachmentId, Integer assignmentId);
    void delete(ClassworkAttachment attachment);
}
