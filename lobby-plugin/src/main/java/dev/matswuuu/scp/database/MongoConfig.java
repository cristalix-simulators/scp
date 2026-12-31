package dev.matswuuu.scp.database;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.Set;

@Data
public class MongoConfig {

    @NotBlank
    private String user;
    @NotBlank
    private String password;
    @NotBlank
    private String database;
    @NotBlank
    private String playerCollection;
    @NotBlank
    private String matchCollection = "matches";
    @NotNull
    private Set<String> hosts = Collections.emptySet();

}
