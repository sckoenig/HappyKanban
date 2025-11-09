package com.happykanbangroup.happykanban.boarddata.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MoodRangeDTO {
  private Integer voteCount;
  private Double average;
  private List<Comment> comments;
  private List<GraphPoint> days;
  private Integer moodCourse;

  @Getter
  @Setter
  @NoArgsConstructor
  private static class GraphPoint {
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate date;
    double value;

    public GraphPoint(LocalDate date, double value) {
      this.date = date;
      this.value = value;
    }
  }

  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Comment {
    private String text;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
  }

  public MoodRangeDTO(List<Mood> moods) {
    voteCount = moods.stream().mapToInt(Mood::getVoteCount).sum();
    if (moods.isEmpty()) {
      average = 0.0;
    } else {
      average = Math.round((moods.stream().mapToDouble(Mood::getAverage).sum() * 10.0) / moods.size()) / 10.0;
    }
    comments = moods.stream().flatMap(mood -> mood.getComments().stream()
            .map(it -> new Comment(it, mood.getDate()))).collect(Collectors.toList());
    days = moods.stream().map(mood -> new GraphPoint(mood.getDate(), Math.round(mood.getAverage() * 10) / 10.0))
            .collect(Collectors.toList());
  }
}
