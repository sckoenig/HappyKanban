package com.happykanbangroup.happykanban.general.dataaccess.api.datatype;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import lombok.*;

import javax.persistence.Embeddable;
import java.util.Objects;

@Embeddable
@NoArgsConstructor
@Getter
@ToString(callSuper = true)
public class Color {

    private String hexCode;

    public Color(String hexCode) throws MalformedColorException {
        if(isValid(hexCode)) throw new MalformedColorException();
        this.hexCode = hexCode;
    }


    private boolean isValid(String hexCode){
        return hexCode == null || !hexCode.matches("#[0-9A-Fa-f]{6}");
    }

    public void setHexCode(String hexCode) throws MalformedColorException {
        if(isValid(hexCode)) throw new MalformedColorException();
        this.hexCode = hexCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Color color = (Color) o;
        return hexCode.equals(color.hexCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hexCode);
    }
}
