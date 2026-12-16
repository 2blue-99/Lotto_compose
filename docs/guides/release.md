# 배포 절차

> 결정: [0044](../decisions/0044-release-by-tag.md) · 버전 규칙: [0010](../decisions/0010-version-release-git.md) · 브랜치: [0002](../decisions/0002-develop-branch.md)

## 배포할 때

1. `develop`에서 버전을 올린다. `presentation/build.gradle.kts`의 `versionName`을 바꾸고 `versionCode`에 1을 더한다.
2. `docs/changelog.md`의 `Unreleased`를 새 버전으로 나눈다.
3. `store/whatsnew/whatsnew-ko-KR`에 출시 노트를 쓴다. 500자까지 쓸 수 있고, 주인님이 먼저 확인한다.
4. 테스트와 빌드를 확인하고, 폰에서 바뀐 화면을 본다.
5. `develop`을 `master`에 그대로 이어 붙이고(fast-forward) 둘 다 푸시한다.
6. `master`에서 `vX.Y.Z` 태그를 만들어 푸시한다. GitHub Actions의 「Release」가 빌드해 Play Console에 초안으로 올린다.
7. 주인님이 Play Console의 프로덕션에서 초안을 확인하고 출시한다.
8. 출시한 뒤 `docs/README.md`의 현재 버전을 고친다.

커밋 · 푸시 · 태그는 주인님이 배포하라고 했을 때만 한다.

## 올리지 않고 연습하기

GitHub의 Actions → Release → Run workflow에서 `master`를 골라 실행한다. 서명과 빌드만 확인하고 Play에는 올리지 않는다.

## 배포가 멈추는 경우

| 멈추는 이유 | 할 일 |
|---|---|
| 태그와 앱 버전이 다르다 | 태그를 지우고 맞는 이름으로 다시 만든다 |
| `master`에 없는 커밋이다 | 5번을 먼저 한다 |
| 출시 노트가 비었거나 500자를 넘는다 | 3번을 고친다 |
| 서명이 지난 배포와 다르다 | `KEYSTORE_BASE64`에 넣은 키 파일이 맞는지 주인님이 확인한다 |
| 이미 올린 `versionCode`다 | `versionCode`를 1 올려 다시 한다 |

## GitHub 시크릿

2026-12-16에 주인님이 모두 등록했다. 값은 다시 볼 수 없고, 같은 이름으로 등록하면 새 값으로 바뀐다. 확인은 `gh secret list`로 이름만 한다.

| 이름 | 내용 |
|---|---|
| `KEYSTORE_BASE64` | 업로드 키 파일 |
| `KEYSTORE_PASSWORD` · `KEY_ALIAS` · `KEY_PASSWORD` | 업로드 키의 비밀번호와 별칭 |
| `GOOGLE_SERVICES_PROD_BASE64` | 운영용 `google-services.json` |
| `LOCAL_PROPERTIES_BASE64` | `local.properties`(광고 ID · 지도 키 · 개발자 이메일). **이 파일을 고치면 시크릿도 다시 등록한다** |
| `PLAY_SERVICE_ACCOUNT_BASE64` | Play Console에 올릴 때 로그인하는 서비스 계정 `play-upload`의 키 |
