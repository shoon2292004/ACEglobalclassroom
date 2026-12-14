package com.globalclassroom.mapper;

import com.globalclassroom.dto.AnnouncementDto;
import com.globalclassroom.dto.ClassworkItemDto;
import com.globalclassroom.dto.StreamActivityDto;
import com.globalclassroom.dto.StreamFeedItemDto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class StreamFeedItemMapper {
    public List<StreamFeedItemDto> toFeed(List<AnnouncementDto> announcements,
                                          List<ClassworkItemDto> classworkItems,
                                          List<StreamActivityDto> reportCardActivities,
                                          Integer classroomId) {
        List<StreamFeedItemDto> feed = new ArrayList<>();
        if (announcements != null) {
            for (AnnouncementDto announcement : announcements) {
                StreamFeedItemDto item = new StreamFeedItemDto();
                item.setType("ANNOUNCEMENT");
                item.setCreatedAt(announcement.getCreatedAt());
                item.setAnnouncement(announcement);
                feed.add(item);
            }
        }
        if (classworkItems != null) {
            for (ClassworkItemDto classwork : classworkItems) {
                boolean assignment = "ASSIGNMENT".equals(classwork.getItemType());
                StreamActivityDto activity = new StreamActivityDto();
                activity.setActivityType(assignment ? "ASSIGNMENT" : "MATERIAL");
                activity.setAuthorName(classwork.getAuthorName());
                activity.setTitle(classwork.getTitle());
                activity.setPostedAt(classwork.getPostedAtFormatted());
                Instant createdAt = classwork.getCreatedAt();
                activity.setCreatedAt(createdAt);
                activity.setUrl(assignment ? classwork.getDetailUrl()
                        : classwork.isLinkMaterial() && classwork.getMaterialExternalUrl() != null
                        ? classwork.getMaterialExternalUrl()
                        : "/classroom/classwork?id=" + classroomId + "&materialId=" + classwork.getId());
                feed.add(toActivityItem(activity));
            }
        }
        if (reportCardActivities != null) {
            for (StreamActivityDto activity : reportCardActivities) feed.add(toActivityItem(activity));
        }
        feed.sort(Comparator.comparing(StreamFeedItemDto::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return feed;
    }

    private StreamFeedItemDto toActivityItem(StreamActivityDto activity) {
        StreamFeedItemDto item = new StreamFeedItemDto();
        item.setType(activity.getActivityType());
        item.setCreatedAt(activity.getCreatedAt());
        item.setActivity(activity);
        return item;
    }

}
