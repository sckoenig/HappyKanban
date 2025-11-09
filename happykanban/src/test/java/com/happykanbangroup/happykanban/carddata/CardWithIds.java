package com.happykanbangroup.happykanban.carddata;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;


/**
 * Data class used for test to map to the received data if a
 * {@link com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card} is sent
 */
public class CardWithIds extends AbstractEntity {
    @NotNull
    private String title;

    private String description;

    @NotNull
    private int priority;

    @NotNull
    private int cost;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime created;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updated;

    private Long assignee;

    @NotNull
    private Long column;

    private Set<Long> assignedLabels;


    public CardWithIds() {
    }

    public CardWithIds(String title, int priority, int cost, LocalDateTime created, LocalDateTime updated, Long column) {
        this.title = title;
        this.priority = priority;
        this.cost = cost;
        this.created = created;
        this.updated = updated;
        this.column = column;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getCost() {
        return cost;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public void setUpdated(LocalDateTime updated) {
        this.updated = updated;
    }

    public Long getAssignee() {
        return assignee;
    }

    public void setAssignee(Long assignee) {
        this.assignee = assignee;
    }

    public Long getColumn() {
        return column;
    }

    public void setColumn(Long column) {
        this.column = column;
    }

    public Set<Long> getAssignedLabels() {
        return assignedLabels;
    }

    public void setAssignedLabels(Set<Long> assignedLabels) {
        this.assignedLabels = assignedLabels;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        CardWithIds that = (CardWithIds) o;

        if (priority != that.priority) return false;
        if (cost != that.cost) return false;
        if (!title.equals(that.title)) return false;
        if (!Objects.equals(description, that.description)) return false;
        if (!created.equals(that.created)) return false;
        if (!updated.equals(that.updated)) return false;
        if (!Objects.equals(assignee, that.assignee)) return false;
        if (!column.equals(that.column)) return false;
        return Objects.equals(assignedLabels, that.assignedLabels);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + title.hashCode();
        result = 31 * result + (description != null ? description.hashCode() : 0);
        result = 31 * result + priority;
        result = 31 * result + cost;
        result = 31 * result + created.hashCode();
        result = 31 * result + updated.hashCode();
        result = 31 * result + (assignee != null ? assignee.hashCode() : 0);
        result = 31 * result + column.hashCode();
        result = 31 * result + (assignedLabels != null ? assignedLabels.hashCode() : 0);
        return result;
    }

}
