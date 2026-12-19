# demo-shop-final

## 빌드·실행
- Java 17, Maven, MySQL 8
- 테스트: `mvn -B test`
- 실행: MySQL에 `src/main/resources/schema.sql`을 적용하고, 환경 변수 `DB_PASSWORD`를 준 뒤
  `mvn spring-boot:run -Dspring-boot.run.profiles=local`
- 화면(`frontend/`): `npm install` 후 `npm run dev` (Vite, 5173). `/api`는 8080으로 넘긴다.

## 계층 규칙
- Controller는 Service만 호출한다. Mapper를 직접 호출하지 않는다.
