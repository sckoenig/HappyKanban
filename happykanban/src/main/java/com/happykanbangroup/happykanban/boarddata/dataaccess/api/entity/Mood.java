package com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.*;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * Represents a board's mood data for a specific day.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Mood extends AbstractEntity {

    @JsonFormat(pattern="yyyy-MM-dd") // TODO: use DTO instead
    @NotNull
    private LocalDate date;
    @NotNull
    private int voteCount;
    @NotNull
    @Column(columnDefinition = "Decimal(10,2) CHECK (average BETWEEN 1 AND 10)")
    @DecimalMin("1.0")
    @DecimalMax("10.0")
    private double average;

    // creates a table for comments, where mood is foreign key with automatic cascade
    @ElementCollection(fetch = FetchType.EAGER)
    @javax.persistence.Column(length = 15000)
    List<String> comments;

    @NotNull
    @ManyToOne
    @OnDelete(action= OnDeleteAction.CASCADE)
    Board board;
}
