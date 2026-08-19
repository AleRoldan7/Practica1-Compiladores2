package utils.colorear;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenColor {

    private int inicioToken;
    private int longitudToken;
    private String color;

    public TokenColor(int inicioToken, int longitudToken, String color) {
        this.inicioToken = inicioToken;
        this.longitudToken = longitudToken;
        this.color = color;
    }

}
