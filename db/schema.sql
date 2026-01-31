CREATE DATABASE IF NOT EXISTS gestion_tests CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_tests;

CREATE TABLE IF NOT EXISTS candidat (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(100) NOT NULL,
  prenom VARCHAR(100) NOT NULL,
  ecole VARCHAR(150) NOT NULL,
  filiere VARCHAR(150) NULL,
  email VARCHAR(150) NOT NULL,
  gsm VARCHAR(40) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS creneau (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  date_exam DATE NOT NULL,
  heure_debut TIME NOT NULL,
  heure_fin TIME NOT NULL
);

CREATE TABLE IF NOT EXISTS session_exam (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code_session VARCHAR(32) NOT NULL,
  candidat_id BIGINT NOT NULL,
  creneau_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (code_session),
  CONSTRAINT fk_session_candidat FOREIGN KEY (candidat_id) REFERENCES candidat(id),
  CONSTRAINT fk_session_creneau FOREIGN KEY (creneau_id) REFERENCES creneau(id)
);

CREATE TABLE IF NOT EXISTS theme (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  libelle VARCHAR(120) NOT NULL,
  UNIQUE (libelle)
);

CREATE TABLE IF NOT EXISTS question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  theme_id BIGINT NOT NULL,
  type VARCHAR(20) NOT NULL,
  enonce TEXT NOT NULL,
  CONSTRAINT fk_question_theme FOREIGN KEY (theme_id) REFERENCES theme(id)
);

CREATE TABLE IF NOT EXISTS option_reponse (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  label VARCHAR(255) NOT NULL,
  is_correct BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES question(id)
);

CREATE TABLE IF NOT EXISTS resultat (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_exam_id BIGINT NOT NULL,
  theme_id BIGINT NOT NULL,
  nb_correct INT NOT NULL,
  nb_total INT NOT NULL,
  score INT NOT NULL,
  date_resultat TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_resultat_session FOREIGN KEY (session_exam_id) REFERENCES session_exam(id),
  CONSTRAINT fk_resultat_theme FOREIGN KEY (theme_id) REFERENCES theme(id)
);

CREATE TABLE IF NOT EXISTS app_setting (
  setting_key VARCHAR(64) PRIMARY KEY,
  setting_value VARCHAR(255) NOT NULL
);

INSERT INTO app_setting(setting_key, setting_value)
SELECT 'question_limit', '20' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM app_setting WHERE setting_key='question_limit');

INSERT INTO app_setting(setting_key, setting_value)
SELECT 'question_seconds', '120' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM app_setting WHERE setting_key='question_seconds');

CREATE TABLE IF NOT EXISTS admin_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash CHAR(64) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO admin_user(username, password_hash, enabled)
SELECT 'admin', SHA2('admin', 256), TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM admin_user WHERE username='admin');
