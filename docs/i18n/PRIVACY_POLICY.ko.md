# Privacy Policy — SaponiLab

**시행일:** 2026년 12월 27일  
**애플리케이션:** SaponiLab (`com.northfield.saponilab`)  
**개발자:** Northfield Software LTD  
**등록 주소:** 89 Queens Head Road, Birmingham, United Kingdom  
**문의 이메일:** maanindersinghsidhu@gmail.com

---

## 1. 오프라인 우선 아키텍처

SaponiLab은 **오프라인 우선(offline-first)** 식물성 비누 및 캔들 배합 원장으로 설계되었습니다. 비누화 가성소다 계산(NaOH, KOH, 듀얼라이 하이브리드), 86가지 오일 지방산 프로파일링, 캔들 향료 함량 스케일링, 숙성 랙 카운트다운, 단위 원가 계산, Glance 홈 화면 위젯, CSV/JSON 백업, 인쇄 가능한 벤치 카드를 포함한 모든 핵심 기능은 인터넷 연결이나 사용자 계정 없이 Android 기기에서 로컬로 작동합니다.

## 2. 기기에 로컬로 저장되는 데이터

기본적으로 저장된 배합, 사용자 정의 오일/왁스 사양, 숙성 시작일 및 스튜디오 환경설정(스튜디오 브랜드 이름, 질량/온도 단위, 통화 기호, 테마 설정)은 SaponiLab의 개인 응용 프로그램 샌드박스내의 로컬 Android 저장소(Room SQLite 데이터베이스 및 Jetpack DataStore)에 독점적으로 저장됩니다.

- **광고 SDK 없음:** SaponiLab에는 타사 광고 네트워크나 행동 추적기가 포함되어 있지 않습니다.
- **데이터 판매 없음:** Northfield Software LTD는 귀하의 배합이나 개인 정보를 데이터 브로커에 판매, 임대 또는 공유하지 않습니다.

## 3. 선택적 AI SDS & IFRA 문서 스캐너 (아틀리에 프로)

**아틀리에 프로**를 잠금 해제하고 공급업체 SDS(안전보건자료), IFRA 인증서 요약 또는 성분 인보이스를 구문 분석하도록 선택한 경우:

- **권한 불필요 사진 선택:** SaponiLab은 시스템 Android 포토 피커(`PickVisualMedia`)를 사용하므로 앱이 사진 라이브러리나 카메라 저장소에 대한 광범위한 액세스를 요청하지 않습니다.
- **일시적 처리:** 구조화된 배합 안전 필드(최대 피부 안전 허용량, 캔들 허용량, 인화점, 단가)를 추출할 목적으로 명시적으로 제출한 특정 텍스트 요약 또는 문서 사진만 TLS를 통해 **Firebase AI Logic (Gemini 2.5 Flash)**으로 전송됩니다. SaponiLab은 외부 서버에 업로드된 SDS 이미지를 유지하지 않습니다.

## 4. 선택적 클라우드 스튜디오 백업 및 다중 기기 동기화 (Atelier Pro)

클라우드 동기화는 엄격하게 **선택 사항(opt-in)**입니다:

- Android 자격 증명 관리자를 통해 **Google로 로그인**을 선택하면 SaponiLab은 격리된 Identity Platform 테넌트(`saponi-lab-4km8q`)를 사용하여 **Firebase Authentication**을 통해 계정을 인증합니다.
- **클라우드에 백업**을 탭하면 저장된 배치 레코드가 전송 중(HTTPS/TLS) 암호화되어 격리된 Cloud Firestore 데이터베이스(`saponi-lab`) 내의 인증된 사용자 ID(`users/{uid}/batches`) 아래에 저장됩니다.
- **아틀리에 프로 -> 선택적 클라우드 스튜디오 동기화**에서 언제든지 로그아웃하거나 `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 동기화된 레코드의 영구 삭제를 요청할 수 있습니다.

## 5. Google Play Billing

선택적 **아틀리에 프로** 구독 및 평생 잠금 해제는 **Google Play Billing**에서 직접 처리합니다. Northfield Software LTD는 신용카드 번호, 은행 세부 정보 또는 결제 자격 증명을 수령하거나 저장하지 않습니다.

## 6. 사용자의 권리 및 데이터 삭제

- **로컬 데이터:** 숙성 랙 작업 공간 내에서 개별 저장된 배치를 삭제하거나 **Android 설정 -> 앱 -> SaponiLab -> 저장소 -> 데이터 지우기**(또는 앱 제거)를 통해 언제든지 모든 로컬 앱 데이터를 지울 수 있습니다.
- **클라우드 데이터 및 문의:** 선택적 클라우드 백업 데이터에 대한 액세스 또는 삭제를 요청하거나 UK GDPR / EU GDPR / CCPA에 따른 개인정보 보호 관련 질문이 있는 경우 **Northfield Software LTD**(`maanindersinghsidhu@gmail.com`)로 문의하세요.
