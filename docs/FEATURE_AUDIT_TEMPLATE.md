# DAMEDAST v8 — Existing Feature Audit

Use this checklist against the previous PWA before implementing feature parity. Mark an item as confirmed only after checking the actual source or running behavior.

| Area | What to inspect | Status |
|---|---|---|
| Screens and routes | Every page, route, modal, and navigation path | Pending source |
| Tools | Exact tool names, inputs, outputs, and limits | Pending source |
| Authentication | Login, registration, session expiry, logout | Pending source |
| User data | Local storage, IndexedDB, remote records, export/import | Pending source |
| Backend | API base URL, endpoints, request/response shapes | Pending source |
| Files | Upload, download, preview, sharing, permissions | Pending source |
| Subscriptions | Free/PRO rules, payment provider, entitlement checks | Pending source |
| Notifications | Push/local notifications and user preferences | Pending source |
| Offline behavior | Cached pages, queued actions, retry rules | Pending source |
| Privacy | Data collected, retention, permissions, policy links | Pending source |
| Localization | Persian strings, RTL exceptions, number/date formats | Pending source |
| Accessibility | Contrast, touch targets, screen-reader labels | Pending source |

## Migration record

For each confirmed feature, record:
1. Existing PWA screen or route.
2. User goal and expected behavior.
3. Required API calls and data fields.
4. Android permission or platform capability, if any.
5. Offline and error behavior.
6. Acceptance test.
7. Migration status: Not started / In progress / Verified / Deferred.

## Important

Do not infer missing features from the product name or old screenshots. Do not delete, rename, or migrate user data until its current format and backup path are understood.
