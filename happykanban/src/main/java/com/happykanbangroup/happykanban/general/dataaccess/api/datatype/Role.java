package com.happykanbangroup.happykanban.general.dataaccess.api.datatype;

import lombok.Getter;

/**
 * Represents a user's access level to a board.
 */
@Getter
public enum Role {
    VIEWER(1),
    WRITER(2),
    ADMIN(3);

    private final int priority;

    Role(int priority) {
        this.priority = priority;
    }

}
