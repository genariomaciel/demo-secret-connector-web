package com.tech_ponto_tech.demo_secret_connector_web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tech_ponto_tech.demo_secret_connector_web.config.SecretConfig;
import com.tech_ponto_tech.demo_secret_connector_web.model.DatabaseCredentials;

@RestController
@RequestMapping("/api/secrets")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SecretController {

  private final SecretConfig secretConfig;

  public SecretController(SecretConfig secretConfig) {
    this.secretConfig = secretConfig;
  }

  @GetMapping("/database")
  public ResponseEntity<DatabaseCredentials> get() {
    DatabaseCredentials secret = secretConfig.getDatabaseCredentials();
    return ResponseEntity.ok(secret);
  }

}
