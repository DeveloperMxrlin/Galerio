package mxrlin.galerio.objects;

import java.util.List;

public record UserDto(String username, List<String> roles) {
}
