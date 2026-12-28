# 개인정보 처리방침 — HearthCycle

**시행일:** 2026년 12월 28일  
**개발자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**연락처:** maanindersinghsidhu@gmail.com  
**웹 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hearth-cycle

## 1. 로컬 우선 데이터 저장
HearthCycle은 Android Room 및 DataStore를 사용하여 주택 부동산, 계절별 유지보수 작업, 가전제품 모델/일련번호, 소모품 사양 및 서비스 기록을 기기에 로컬로 저장합니다. 계정을 생성하지 않고도 완전한 오프라인 유지보수 일정, 수명 게이지, 로컬 알림 및 CSV/JSON 내보내기를 사용할 수 있습니다.

## 2. 선택적 클라우드 동기화 및 인증 (Pro)
설정에서 Google 로그인을 선택하는 경우, HearthCycle은 기기 간에 가구 기록을 동기화할 목적으로만 Firebase Authentication(테넌트 격리) 및 Cloud Firestore를 사용합니다. 언제든지 로그아웃할 수 있습니다.

## 3. 선택적 CameraX 및 Gemini 2.5 Flash 명판 스캐너 (Pro)
카메라 권한(`android.permission.CAMERA`)은 명판 사양 스캐너를 열 때만 요청됩니다. 캡처하거나 선택한 사진은 제조사, 모델, 일련번호 및 필터 치수를 추출하기 위한 명시적인 작업 시에만 분석되며 광고에 사용되지 않습니다.

## 4. 알림
알림 권한(`android.permission.POST_NOTIFICATIONS`)은 "완료로 표시" 및 "7일 연기" 작업이 포함된 로컬 유지보수 알림을 전달하는 데만 독점적으로 사용됩니다.

## 5. 광고 및 타사 추적기 없음
HearthCycle에는 광고 SDK나 타사 행동 분석 추적기가 포함되어 있지 않습니다.

## 6. 데이터 휴대성 및 삭제
언제든지 전체 바인더를 CSV 또는 JSON으로 내보내거나, 앱에서 개별 시스템이나 작업을 삭제하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 계정 데이터 삭제를 요청할 수 있습니다.
