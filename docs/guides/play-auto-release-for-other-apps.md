# 다른 앱에 Play 자동 배포 적용하기

이 파일 하나만 다른 컴퓨터의 Claude에게 주면 된다. 행운로또에 만든 방식(2026-12-16)을 다른 앱에 옮기는 방법이다.

**만들려는 것**: 주인님이 「배포해」라고 하면 Claude가 버전을 올리고 태그를 푸시한다. GitHub가 배포용 키로 서명해 빌드하고 Play Console 프로덕션에 **초안**으로 올린다. 출시 버튼은 주인님이 누른다.

## Claude가 지킬 것

- 키 파일, 비밀번호, 서비스 계정 파일을 열거나 입력하지 않는다. 명령만 만들어 주고, 실행과 입력은 주인님이 한다.
- 비밀번호를 채팅에 적어 달라고 하지 않는다. 시크릿은 `gh secret list`로 이름만 확인한다.
- 커밋 · 푸시 · 태그는 주인님이 배포하라고 했을 때만 한다.
- 초안으로만 올린다(`status: draft`). 바로 출시하게 바꾸는 것은 주인님이 정한다.
- 작업하기 전에 그 앱의 배포 문서와 `release.yml`을 먼저 읽는다. 아래 표는 2026-12-16에 본 상태라서 달라졌을 수 있다.

## 앱별로 남은 일

| | 내돈지켜 | 쉬운 거래처 관리 |
|---|---|---|
| 저장소 | `2blue-99/allowance-manager`(비공개) | `2blue-99/client-manager`(비공개) |
| 스토어 패키지 이름 | `com.allowance.manager` | `com.factory.factory_map_project.release` (끝에 `.release`가 붙는다) |
| 앱 모듈 | `app` | `presentation` |
| 빌드 파일 위치 | `app/build/outputs/bundle/release/app-release.aab` | `presentation/build/outputs/bundle/release/presentation-release.aab` |
| 태그로 서명 빌드 | 이미 된다 | 이미 된다 |
| 버전 번호 | 태그와 실행 번호로 저절로 정해진다 | 태그와 실행 번호(+6)로 저절로 정해진다 |
| Play에 올리기 | **없다. 이번에 더한다** | **없다. 이번에 더한다** |

두 앱 모두 키 시크릿은 이미 등록되어 있다. 서비스 계정 시크릿 하나만 더 넣고, `release.yml` 끝에 단계를 더하면 된다.

## 1. 주인님이 할 일

서비스 계정은 행운로또에서 만든 것을 같이 쓴다. 새로 만들지 않는다.

```text
play-upload@lucky-lotto-3ef62.iam.gserviceaccount.com
```

1. [Play Console의 사용자 및 권한](https://play.google.com/console/users-and-permissions)에서 이 계정을 누르고, 앱 권한에 적용할 앱이 있는지 본다. 없으면 추가한다.
2. 켤 권한은 두 개다: **앱 정보 보기(읽기 전용)**, **프로덕션으로 출시, 기기 제외, Play 앱 서명 사용**. 관리자와 재무 데이터는 켜지 않는다.
3. 서비스 계정 파일 `play-upload.json`을 시크릿에 넣는다. 파일은 집 컴퓨터의 `Desktop\keys`에 있다. 시크릿은 저장소에 저장되므로 **집 컴퓨터에서 한 번만 넣으면 다른 컴퓨터에서는 할 필요가 없다.** 파일을 다른 컴퓨터로 옮기지 않는 편이 안전하다.

```powershell
gh secret set PLAY_SERVICE_ACCOUNT_BASE64 -R 2blue-99/allowance-manager --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\Users\USER\Desktop\keys\play-upload.json")))
```

```powershell
gh secret set PLAY_SERVICE_ACCOUNT_BASE64 -R 2blue-99/client-manager --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\Users\USER\Desktop\keys\play-upload.json")))
```

파일 내용을 그대로 넣지 않고 base64(파일을 글자로 바꾼 것)로 넣는다. PowerShell에서 JSON을 그대로 넘기면 따옴표가 사라져 내용이 깨진다.

## 2. Claude가 할 일 — 서명 빌드가 이미 되는 앱

### 출시 노트 파일을 만든다

`store/whatsnew/whatsnew-ko-KR`에 쓴다. 확장자가 없고, 500자까지 쓸 수 있다. 배포할 때마다 이 파일을 고치고 주인님께 먼저 보여 준다. git에 커밋되어 있어야 GitHub가 읽을 수 있다. 내돈지켜의 `store-listing/`은 커밋하지 않는 폴더라서 쓸 수 없다.

### 지난 배포의 서명 지문을 구한다

엉뚱한 키로 서명했을 때 멈추게 하려는 것이다. 지문은 공개해도 되는 값이고 비밀번호가 필요 없다.

```powershell
gh release download vX.Y.Z -R 2blue-99/저장소 -p "*.aab"
```

```powershell
keytool -printcert -jarfile 받은파일.aab
```

나온 글 가운데 `SHA256:` 뒤의 값을 쓴다. 반드시 **실제로 Play에 올린 파일**에서 구한다.

### `release.yml`의 서명 빌드 단계 바로 뒤에 더한다

`패키지 이름`, `빌드 파일 위치`, `지문`을 그 앱의 값으로 바꾼다. 두 앱의 `release.yml`은 정식 태그(`vX.Y.Z`)일 때만 `prerelease`가 `false`라서, 시험용 태그(`-rc.N/dev`, `-rc.N/prod`)는 Play에 올라가지 않는다.

```yaml
      - name: Check before Play upload
        if: steps.vars.outputs.prerelease == 'false'
        run: |
          LEN=$(python3 -c "print(len(open('store/whatsnew/whatsnew-ko-KR', encoding='utf-8').read().strip()))")
          [ "$LEN" -ge 1 ] && [ "$LEN" -le 500 ] || { echo "::error::출시 노트는 1~500자여야 합니다(지금 $LEN 자)"; exit 1; }
          EXPECTED="지문"
          ACTUAL=$(keytool -printcert -jarfile 빌드_파일_위치 | sed -nE 's/^[[:space:]]*SHA256: *//p' | head -1)
          [ "$ACTUAL" = "$EXPECTED" ] || { echo "::error::서명이 지난 배포와 다릅니다"; exit 1; }

      - name: Restore Play account
        if: steps.vars.outputs.prerelease == 'false'
        env:
          PLAY_SERVICE_ACCOUNT_BASE64: ${{ secrets.PLAY_SERVICE_ACCOUNT_BASE64 }}
        run: echo "$PLAY_SERVICE_ACCOUNT_BASE64" | base64 -d > "$RUNNER_TEMP/play.json"

      - name: Upload to Play as draft
        if: steps.vars.outputs.prerelease == 'false'
        uses: r0adkll/upload-google-play@e738b9dd8f2476ea806d921b64aacd24f34515a5 # v1.1.5
        with:
          serviceAccountJson: ${{ runner.temp }}/play.json
          packageName: 패키지_이름
          releaseFiles: 빌드_파일_위치
          tracks: production
          status: draft
          whatsNewDirectory: store/whatsnew
```

`@` 뒤의 긴 값은 도구의 고유 번호다. 서비스 계정을 넘겨받는 외부 도구라서, 버전 이름 대신 고유 번호로 고정해 몰래 바뀌지 않게 한다.

### 문서를 고친다

그 앱의 배포 문서에서 「Play Console 업로드는 수동」을 「초안까지 자동, 출시는 주인님」으로 고치고, 결정 기록을 남긴다. 시크릿 표에 `PLAY_SERVICE_ACCOUNT_BASE64`를 더한다.

## 3. 처음 적용한 뒤 배포할 때

1. `develop`에서 고친 것을 커밋하고 푸시한다.
2. `develop`을 `master`에 그대로 이어 붙이고(fast-forward) 푸시한다.
3. 이미 올린 버전보다 높은 `vX.Y.Z` 태그를 `master`에 만들어 푸시한다.
4. `gh run watch`로 끝까지 보고, 「Upload to Play as draft」가 성공했는지 확인한다.
5. 주인님께 Play Console → 앱 → 프로덕션에서 초안을 확인하고 출시하시라고 알린다.

Play에 올리는 단계는 연습할 수 없다. 새로 배포할 버전이 생겼을 때 처음 확인된다.

## 4. 서명 빌드도 아직 없는 앱

행운로또의 파일을 보고 똑같이 만든다. 저장소가 공개되어 있어 어느 컴퓨터에서나 볼 수 있다.

- [release.yml](https://github.com/2blue-99/Lotto_compose/blob/master/.github/workflows/release.yml): 테스트, 서명 빌드, 서명 검사, Play 올리기
- [build.gradle.kts](https://github.com/2blue-99/Lotto_compose/blob/master/presentation/build.gradle.kts): `KEYSTORE_PATH`가 있을 때만 배포용 키로 서명하는 부분

시크릿은 일곱 개다: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, `GOOGLE_SERVICES_PROD_BASE64`, `LOCAL_PROPERTIES_BASE64`(`local.properties`를 읽는 앱만), `PLAY_SERVICE_ACCOUNT_BASE64`.

알아 둘 것:

- 스토어에 처음 올리는 앱은 첫 파일을 손으로 올려야 한다. 그다음부터 자동으로 올릴 수 있다.
- `local.properties`에서 `sdk.dir` 줄은 빼고 되살린다. 주인님 컴퓨터의 경로라서 GitHub에서는 빌드가 실패한다.
- 개발용 `google-services.json`을 시크릿에 넣지 않았다면 전체 `./gradlew test` 대신 운영용 테스트만 돌린다.
- 공개 저장소이면 빌드 파일을 GitHub Release에 올리지 않는다. 누구나 받을 수 있다.

## 멈췄을 때

| 보이는 것 | 살펴볼 것 |
|---|---|
| 권한이 없다(403, permission) | Play Console에서 그 앱의 권한을 주었는지 본다. 방금 주었다면 시간이 지난 뒤 다시 실행한다 |
| `Package not found` | 패키지 이름이 스토어와 같은지 본다 |
| 이미 쓴 버전 번호다 | `versionCode`를 올린다 |
| `No key with alias`: 키 파일은 열렸지만 그 이름의 키가 없다 | `KEY_ALIAS`가 틀렸다. 지난 배포 AAB 안의 `META-INF/이름.RSA` 파일 이름(대문자, 여덟 글자까지)이나 Android Studio 서명 창의 Key alias에서 맞는 이름을 확인하고, 주인님이 다시 넣는다 |
| 비밀번호가 틀리다 | 주인님이 같은 이름으로 시크릿을 다시 넣고, GitHub에서 실패한 작업만 다시 실행한다 |
| 서명이 지난 배포와 다르다 | 지문을 구한 파일과 시크릿에 넣은 키 파일이 맞는지 본다. 검사를 지우고 올리지 않는다 |

## 확인한 것과 확인하지 못한 것

- 행운로또 2.1.1(versionCode 14)이 2026-12-16에 이 방식으로 Play Console 프로덕션에 초안으로 올라갔다. 처음부터 끝까지 4분쯤 걸렸다.
- 첫 실행은 `KEY_ALIAS`가 틀려 서명 단계에서 멈췄다. 값을 다시 넣고 실패한 작업만 다시 실행하니 됐다. 태그나 버전은 바꾸지 않았다.
- 내돈지켜와 쉬운 거래처 관리에는 아직 적용해 보지 않았다.
