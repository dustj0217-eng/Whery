어디갔지? (Whery)

숙명여자대학교 교내와 학교 주변의 분실물·습득물을 찾는 Android 앱입니다. 물건의 특징이나 장소로 글을 검색하고, 게시물에서 작성자와 1:1로 대화해 반환을 조율할 수 있습니다

실행 환경

Android Studio 및 Android SDK Platform 37

Android 7.0(API 24) 이상 기기 또는 Google Play가 포함된 에뮬레이터

인터넷 연결 및 Google 로그인용 Google Play 서비스

실행 방법

시연에 사용한 최종 브랜치를 내려받습니다.

Android Studio에서 File → Open을 선택하고 settings.gradle.kts와 app/이 있는 폴더를 엽니다.

app/google-services.json이 있는지 확인합니다. 파일이 없으면 팀의 Firebase 담당자에게 com.whery.app용 설정 파일을 받아 해당 경로에 넣습니다.

Gradle 동기화를 완료합니다. SDK 37이 없으면 SDK Manager에서 설치합니다.

USB 디버깅을 허용한 기기 또는 에뮬레이터를 선택하고 app 구성을 **Run ▶**으로 실행합니다.

기능 확인

비로그인 — 홈에서 최근 게시물을 확인하고 검색 결과에서 상세 화면을 엽니다.

Google 로그인 — 분실 또는 습득 글을 등록합니다. 마이페이지에서 본인 글을 확인할 수 있습니다.

채팅 및 알림 — 다른 계정으로 해당 글을 열어 메시지를 보냅니다. 작성자 계정에서 앱 내 알림을 눌러 대화방으로 이동합니다.

반환 완료 — 작성자가 상세 화면에서 반환 완료를 선택하면 진행 중인 목록에서 빠지고 마이페이지의 반환 완료 탭에 표시됩니다.

선택 사항 — 마이페이지에서 숙명여대 이메일로 받은 6자리 번호를 입력해 학교 이메일을 인증합니다. 일반 Google 계정만으로도 글 등록과 채팅이 가능합니다.

외부 서비스 설정

팀의 기존 서비스를 사용하는 경우 아래 설정을 그대로 사용합니다. 별도 환경에서 실행할 때는 다음 항목을 확인합니다.

기능

필요한 설정

로그인·게시물·채팅·알림

Firebase Authentication에서 Google 로그인을 활성화하고 Cloud Firestore의 접근 규칙과 인덱스를 구성합니다.

게시물 사진 업로드

PostViewModel.kt의 cloudName과 uploadPreset을 Cloudinary 설정에 맞춥니다.

학교 이메일 인증

MemberRepository.kt의 verificationApiUrl에 배포한 Google Apps Script 웹 앱 URL을 지정합니다. 서버의 스크립트 속성에 FIREBASE_PROJECT_ID와 FIREBASE_API_KEY를 설정합니다.

다른 PC에서 Google 로그인이 실패할 때

프로젝트 루트에서 Windows PowerShell은 .\gradlew.bat :app:signingReport, macOS/Linux는 ./gradlew :app:signingReport를 실행합니다. 출력의 debug 항목에서 SHA-1을 확인하고 Firebase 담당자에게 해당 지문 등록을 요청합니다. 설정 파일을 갱신했다면 앱을 다시 빌드합니다.
