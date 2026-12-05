package com.sha.taravosh.api;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "learning.api")
public record ApiProperties(String providerBaseUrl, String externalBaseUrl) { }

