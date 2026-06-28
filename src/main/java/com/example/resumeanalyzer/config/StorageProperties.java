package com.example.resumeanalyzer.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties
{
    private Path location = Path.of("work", "storage", "resumes");

    public Path getLocation()
    {
        return location;
    }

    public void setLocation(Path location)
    {
        this.location = location;
    }
}

