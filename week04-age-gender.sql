-- [4주차 연습문제] 사용자 추가 및 출력하기 — VS Code MySQL 확장에서 spring DB 를 선택하고 실행
-- 서버를 한 번 재시작하면 ddl-auto 가 testdb 표에 age, gender 컬럼을 추가한다. 그 뒤에 실행한다.

USE spring;

-- ① 기존 홍길동에 나이 · 성별 넣기
UPDATE testdb SET age = 25, gender = '남' WHERE name = '홍길동' AND id > 0;

-- ② 사용자 추가 (같은 이름이 이미 있으면 건너뜀)
INSERT INTO testdb (name, email, address, age, gender)
SELECT t.name, t.email, t.address, t.age, t.gender
FROM (
    SELECT '아저씨' AS name, 'ajussi@example.com' AS email, '인천시' AS address, 40 AS age, '남' AS gender
    UNION ALL SELECT '김영희', 'younghee@example.com', '안양시', 30, '여'
    UNION ALL SELECT '이철수', 'chulsoo@example.com', '수원시', 22, '남'
) t
WHERE NOT EXISTS (SELECT 1 FROM testdb d WHERE d.name = t.name);

-- ③ 확인
SELECT id, name, age, gender FROM testdb ORDER BY id;
