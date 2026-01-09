package com.tech_ponto_tech.demo_secret_connector_web.config;

import java.net.URI;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.tech_ponto_tech.demo_secret_connector_web.model.DatabaseCredentials;
import com.techpontotech.secretconnector.SecretManagerConnector;
import com.techpontotech.secretconnector.converter.impl.SecretConverters;

import jakarta.annotation.PostConstruct;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

@Configuration
public class SecretConfig {

  private DatabaseCredentials databaseCredentials;

  public SecretConfig() {
  }

  @PostConstruct
  public void loadSecrets() {
    this.databaseCredentials = getSecret();
  }

  @Bean
  public DatabaseCredentials getDatabaseCredentials() {
    return databaseCredentials;
  }

  public static DatabaseCredentials getSecret() {
    SecretManagerConnector<String> connector = new SecretManagerConnector(createForLocalStack());

    return connector.get("product/database/credentials", SecretConverters.asObject(DatabaseCredentials.class));
  }

  private static SecretsManagerClient createForLocalStack() {
    return SecretsManagerClient.builder()
    .region(Region.of(System.getenv("AWS_REGION")))
    .endpointOverride(URI.create(System.getenv("AWS_ENDPOINT_URL"))) 
    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(System.getenv("AWS_ACCESS_KEY_ID"), System.getenv("AWS_SECRET_ACCESS_KEY"))))
    .build();
  }
}
