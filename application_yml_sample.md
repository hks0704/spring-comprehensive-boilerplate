## 설계 원칙

- application.yml : 프로필 오케스트레이션
- application-dev.yml : 개발 환경 설정
- application-prod.yml : 운영 환경 설정
- application-db.yml : DB/JPA 설정
- application-jwt.yml : JWT 설정
- application-oauth.yml : OAuth2 설정
- application-redis.yml : Redis 설정
- application-s3.yml : AWS S3 설정

민감정보는 절대 Git에 커밋하지 않고
환경변수(.env, Docker Secret, GitHub Secret 등)로 관리한다.

---

## application.yml 기본 폴더구조

```text
resources/
├── application.yml
├── application-db.yml
├── application-dev.yml
├── application-jwt.yml
├── application-mail.yml
├── application-oauth.yml
├── application-prod.yml
├── application-redis.yml
└── application-s3.yml
```

---

## 보안 원칙

- API Key, Secret Key, JWT Secret은 절대 Git에 커밋하지 않는다.
- application-local.yml, .env 파일은 .gitignore에 포함한다.
- 운영환경은 IAM Role 또는 Secret Manager 사용을 권장한다.
- 운영 DB 계정 정보는 환경변수로 주입한다.

---

## application.yml
- 전체 yml 설정 파일을 연결하는 오케스트레이션 설정 파일
### 템플릿 예시
```yaml
spring:
  output:
    ansi:
      enabled: always # Console Color Setting

  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Seoul

  profiles:
    activate: dev # default 설정, 필요시 운영 환경 설정(prod)으로 변경
    group:
      dev:
        - redis
        - oauth
        - jwt
        - db
        - s3
      prod:
        - redis
        - oauth
        - jwt
        - db
        - s3
```

---

## application-db.yml
- DB, JPA 연결 환경을 설정
### 템플릿 예시

```yaml
spring:
  config:
    activate:
      on-profile: db

  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 10

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        default_batch_fetch_size: 500
        format_sql: true
```

---

## application-dev.yml
- 개발환경에서의 Redis, 문서화, 로깅 등의 설정
### 템플릿 예시
```yaml
spring:
  config:
    activate:
      on-profile: dev

  datasource:
    url: jdbc:mysql://localhost:3306/template?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
    username: ${USERNAME}
    password: ${PASSWORD}


  data:
    redis:
      host: localhost
      port: 6379
      password: ${PASSWORD}

springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui
    display-request-duration: true
  paths-to-match: /api/**

logging:
  level:
    root: INFO
    org.hibernate.SQL: debug
    org.springframework.web: DEBUG
    org.springframework.messaging: DEBUG
    org.springframework.web.socket: DEBUG
    org.springframework.security: DEBUG

cloud:
  aws:
    s3:
      bucket: template-bucket
      presigned-url:
        expiration-seconds: 900
    credentials:
      accessKey: ${S3_ACCESSKEY}
      secretKey: ${S3_SECRETKEY}
    endpoint: http://localhost:9000
    region:
      static: ap-northeast-2
    stack:
      auto: false

cors:
  allowed-origins:
    - "http://localhost:5173"
    - "http://localhost:8080"
    - "https://localhost:8080"

server:
  port: 8080
```

---

## application-jwt.yml
- jwt 토큰 관련 설정
### 템플릿 예시
```yaml
spring:
  config:
    activate:
      on-profile: jwt

  jwt:
    secret: ${Base64 Key}
    access-expiration: 1800000 # 30 * 60 * 1000L
    refresh-expiration: 1296000000 # 15 * 24 * 60 * 60 * 1000L
```

---

## application-mail.yml
- 메일 발송(SMTP) 관련 설정
### 템플릿 예시
```yaml
# 준비중
```

---

## application-oauth.yml
- 소셜로그인 관련 설정
### 템플릿 예시
```yaml
# 카카오 로그인
spring:
  config:
    activate:
      on-profile: oauth

  security:
    oauth2:
      client:
        registration:
          naver:
            client-id: ${NAVER_CLIENT_ID} # 발급 받은 Client ID
            client-secret: ${NAVER_CLIENT_SECRET} # 발급 받은 Client Secret
            client-authentication-method: client_secret_post
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/{action}/oauth2/code/{registrationId}"
            #            scope:
            #              - name
            #              - email
            #              - profile_image
            client-name: Naver
          google:
            client-id: ${GOOGLE_CLIENT_ID} # 발급 받은 Client ID
            client-secret: ${GOOGLE_CLIENT_SECRET} # 발급 받은 Client Secret
            scope: # 기본 값 openid,profile,email => profile, email 로 설정 변경
              - profile
              - email
          kakao:
            client-id: ${KAKAO_RESTAPI_KEY}
            client-secret: ${KAKAO_CLIENT_SECRET}
            redirect-uri: http://localhost:8080/login/oauth2/code/kakao # redirect-uri
            # "{baseUrl}/{action}/oauth2/code/{registrationId}"

            authorization-grant-type: authorization_code
            client-authentication-method: client_secret_post # Spring Boot 3.X에서는 POST면 오류
            client-name: Kakao
            scope:
              - profile_nickname
        #              - account_email # 변경된 정책상 추가적인 권한 인증이 필요
        #              - profile_image

        provider:
          kakao:
            authorization-uri: https://kauth.kakao.com/oauth/authorize
            token-uri: https://kauth.kakao.com/oauth/token
            user-info-uri: https://kapi.kakao.com/v2/user/me
            user-info-authentication-method: header
            user-name-attribute: id # Kakao 응답 값 id, connected_at, properties, kakao_account 중 id 지정
          naver:
            authorization-uri: https://nid.naver.com/oauth2.0/authorize
            token-uri: https://nid.naver.com/oauth2.0/token
            user-info-uri: https://openapi.naver.com/v1/nid/me
            user-info-authentication-method: header
            user-name-attribute: response # Naver 응답 값 resultCode, message, response 중 response 지정

```

---

## application-prod.yml
- 운영환경 관련 설정
### 템플릿 예시
```yaml
spring:
  config:
    activate:
      on-profile: prod

  datasource:
    url: jdbc:mysql://prod-rds:3306/prod_db
    username: prod_user
    password: ${PROD_DB_PASSWORD}

  data:
    redis:
      host: redis-prod.internal
      port: 6379
      password: ${REDIS_PASSWORD}

server:
  port: 8080 # 혹은 80 / 443 (nginx 앞단이면 그대로 둬도 OK)

cors:
  allowed-origins:
    - "https://your-service.com"
    - "https://www.your-service.com"


logging:
  level:
    root: INFO
    org.springframework.web: WARN
    org.springframework.messaging: WARN

cloud:
  aws:
    s3:
      bucket: real-prod-bucket
    credentials:
      accessKey: ${S3_ACCESSKEY}
      secretKey: ${S3_SECRETKEY}
    region:
      static: ap-northeast-2
```

---

## application-redis.yml
- Redis 관련 설정
### 템플릿 예시
```yaml
spring:
  config:
    activate:
      on-profile: redis
```

---

## application-s3.yml
- s3 관련 설정
### 템플릿 예시
```yaml
spring:
  config:
    activate:
      on-profile: s3
```
