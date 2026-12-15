---
title: "OmniShelf — 이 인용 뒤에 있는 리더"
description: "공유된 인용 카드를 열었습니다. 그것을 만든 앱은 무료 오픈 소스 Android 리더입니다: 34개 형식, 오프라인 음성 읽어주기, 광고 없음, 인앱 결제 없음, 추적 없음."
eyebrow: "공유 카드"
---

# 누군가 인용을 공유했습니다

Android용 무료 전자책·문서 리더인 **OmniShelf**로 만들어진 것입니다. 카드는 보낸 사람의
휴대전화에서, 이미 그 안에 있던 책에서 렌더링되었습니다. 만들려고 서버에 올라간 것도 없고,
보내려고 올라간 것도 없습니다.

## 이것이 무엇인지

이미 소유한 책을 위한 리더입니다. 34개 파일 형식 — PDF, EPUB, MOBI, AZW3, FB2, DJVU, 만화
아카이브 CBZ와 CBR, DOCX, ODT, RTF, Markdown, 일반 텍스트 등 — 을 열고, 55개 언어의 음성
읽어주기와 함께 오프라인에서 읽습니다.

광고도, 인앱 결제도, 구독도, 계정도, 어떤 종류의 추적 코드도 없습니다. 애플리케이션에는 분석
SDK가 없고 광고 ID를 읽지 않습니다. 당신의 책, 하이라이트, 읽기 진행 상태는 휴대전화에
남습니다. 프로젝트는 서버를 운영하지 않습니다. 소스는 AGPL-3.0이므로 그 모든 것은 믿는 대신
검증할 수 있습니다.

## 다섯 가지 카드 레이아웃

연 카드는 다섯 가지 중 하나입니다. 읽던 테마를 따르며, 각각이 구절, 날짜, 작은 크레딧을 다른
배치로 놓습니다.

<figure>
  <img src="/shots/card-date.jpg" width="480" height="640" alt="큰 날짜, 구절, OmniShelf 크레딧이 들어간 밝은 인용 카드" loading="lazy" />
  <figcaption>Date — 읽은 날을 크게.</figcaption>
</figure>

<figure>
  <img src="/shots/card-quote.jpg" width="480" height="640" alt="인용 부호, 구절, QR 코드가 들어간 어두운 인용 카드" loading="lazy" />
  <figcaption>Quote — 어둡고, 구절이 앞에 옵니다.</figcaption>
</figure>

<figure>
  <img src="/shots/card-spine.jpg" width="480" height="640" alt="빨간 책등과 세로 날짜가 들어간 어두운 인용 카드" loading="lazy" />
  <figcaption>Spine — 긴 구절을 위한 비대칭 카드.</figcaption>
</figure>

<figure>
  <img src="/shots/card-frame.jpg" width="480" height="640" alt="테두리가 있고 구절이 가운데, 크레딧이 아래에 있는 밝은 인용 카드" loading="lazy" />
  <figcaption>Frame — 테두리가 있고, 텍스트가 가운데.</figcaption>
</figure>

모든 카드는 이 페이지로 가는 QR 코드를 구석에 담고 있습니다. 당신이 여기에 온 길입니다.

## 잘하는 것

- 기기 자체의 음성을 쓰는 음성 읽어주기, 연결 없이 작동
- 주간, 야간, 세피아, 사용자 지정 테마, 타이포와 간격의 세밀한 조절
- 하이라이트, 노트, 책갈피, 선반의 이어 읽기 카드
- 선반 다섯 개, 레이아웃 네 가지, 즉시 검색, OPDS 카탈로그
- 휴대전화 언어를 따르는 55개 인터페이스 언어

## 하지 않는 것

- DRM 없음: Adobe, Kindle, LCP 책은 열리지 않습니다
- 기기 간 동기화 없음: 계정이 없으므로 동기화할 서버도 없습니다
- iOS 버전 없음
- 클라우드 라이브러리 없음, 추천 없음, 소셜 피드 없음

## 받는 곳

- [Google Play](https://play.google.com/store/apps/details?id=cc.omnishelf.reader) — 평범한
  설치, 업데이트는 Play가 처리
- [릴리스 페이지의 APK](/apk/) — 서명되었고, 공개된 SHA-256을 갖추어, Play가 없는 휴대전화용
- [Source code](https://github.com/tt7247129-sys/omnishelf) — AGPL-3.0

## 직접 카드 만들기

읽는 중에 단어를 길게 눌러 선택 패널을 열고 **인용 공유**를 고릅니다. 다섯 가지 레이아웃, 카드는
읽던 테마를 따르며, 텍스트 위에 워터마크도 없고 계정도 필요 없습니다.

리더 사이에서 고민 중이라면 [비교](/compare/)에 각 경쟁 제품이 더 나은 선택인 지점이 적혀
있고, [FAQ](/faq/)가 나머지에 답합니다.
