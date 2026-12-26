# DR-RESTORE — Feature test matrix (Roman Urdu)

**Status ka matlab:**
- **Code check:** code padha gaya aur CI build (compile + unit tests) pass hai.
- **Device test:** asli Android phone par chala kar dekha gaya. **Abhi tak koi feature device par test nahi hua.**

Har feature ke liye: kya karta hai, user kahan se khole, kyun use kare, aur wahan kya karna hai.

| # | Feature | Kya karta hai | Kaise khole | Kyun use kare | Wahan user kya kare | Code check | Device test |
|---|---|---|---|---|---|---|---|
| 1 | Splash | App khulte hi startup dikhata hai. Startup fail ho to "We couldn't start" aur Retry. | App launch karein | App ka pehla screen | Wait karein. Error ho to Retry dabayein | Pass | Pending |
| 2 | Onboarding (3 slides) | App ke kaam aur limits batata hai. Sirf pehli launch par dikhta hai (first-run flag). | Pehli launch par khud aata hai | Kaam samajh kar aage barhna | Slides parhein, Skip ya Done dabayein | Pass (flag fix) | Pending |
| 3 | Storage access | Photos/videos aur (sideload mein) All files access ki permission. Status row real status dikhata hai. | Onboarding ke baad ya Settings se | Scan ke liye read access zaroori | "Allow" dabayein, system dialog mein grant karein | Pass | Pending |
| 4 | Home | Chaar tools ke cards aur last restored file. Counts sirf real scan se. | Launch ke baad default screen | Tools tak jaldi pahunchna | Card par tap karein. Pehle scan se pehle "Not scanned yet" dikhega | Pass (demo counts hata diye) | Pending |
| 5 | Photo Recovery — Scan | MediaStore trash, gallery photos/videos, aur (sideload) shared storage ka folder walk. Progress real. | Home → Photo Recovery | Deleted/trash photos dhoondhna aur normal gallery files review karna | Scan shuru karein. Chahein to Cancel (cancel par kuch save nahi hota) | Pass (gallery scan add) | Pending |
| 6 | Recovered (Results) | Items date ke group aur category (VIDEOS, PHOTOS, OTHER FILES) mein. Tabs: Trash, Hidden, Thumbnail, Cache, Gallery. Har tab ka apna empty message. Photo rows par real thumbnail. | Scan ke baad | Items ko samajh kar chunna | Tab chunein, item select karein, Preview kholen | Pass | Pending |
| 7 | Preview — image | Photo real size mein (2048 px tak sample) dikhati hai. | Recovered list mein item tap karein | Photo dekh kar confirm karna | Zoom/scroll karein. Badges (confidence aur source) dekhein | Pass | Pending |
| 8 | Preview — video | Video real VideoView mein chalti hai. | Recovered list mein video tap karein | Video chala kar check karna | Play dabayein | Pass | Pending |
| 9 | Share (picture/video) | FileProvider ke zariye share sheet kholti hai (WhatsApp, Gmail waghera). | Preview screen par Share | Photo/video kisi aur app ko bhejna | Share dabayein, app chunein | Pass | Pending |
| 10 | Select + Restore | Selected items real restore karti hain (Restorer). Demo ids refuse hote hain. Progress aur result dialog. | Results mein select button, phir Restore | Items wapas phone mein save karna | Items select karein, Restore dabayein, result dialog parhein | Pass (RestorerTest) | Pending |
| 11 | Restore history | Pichle restore ki real list. | Settings screen ke andar (history list) | Kya restore hua tha yeh dekhna | List dekhein | Pass | Pending |
| 12 | WhatsApp Recovery — setup | Notification access ka setup aur steps. WhatsApp "Deleted" heuristic hai, guaranteed nahi. | Home → WhatsApp Recovery | WhatsApp messages ke notifications ko save karna | Notification access allow karein | Pass | Pending |
| 13 | Messages (WhatsApp) | Notification se capture kiye messages. Threads real hain. | WhatsApp Recovery ke baad Messages | Notification mein aaye messages dobara dekhna | Thread kholein | Pass (demo fallback hata diya) | Pending |
| 14 | Analysis — SMS backup | XML SMS backup file import (sirf XML). Import ab app restart ke baad bhi rehta hai. Confidence `imported`. | Analysis tab → SMS backup → file chunein | Purane SMS backup se messages dekhna | File chunein, import ka result dekhein | Pass (persistence add) | Pending |
| 15 | Analysis — File check | File copy karke header check. Copy 512 MB par ruk jati hai, size pata na ho to bhi. | Analysis tab → File check → file chunein | Kisi file ki asal type aur halat check karna | File chunein, result parhein | Pass (size cap add) | Pending |
| 16 | Settings | Access status, app info, aur real toggles. Demo toggles hata diye. | Bottom bar → Settings | Permissions aur app ki maloomat dekhna | Status dekhein, permission change karein | Pass | Pending |
| 17 | Thumbnails in lists | Photos ke real chhote thumbnails (cache). Videos par icon. | Results list | Photo pehchanna bina kholne ke | Dekhein | Pass (new) | Pending |

## Abhi open issues (jo code se hal nahi hue)

- **Play Protect install block:** code mein wajah confirm nahi hui. Release signing (v1 + v2) add ho chuki hai, lekin self-signed key se "unknown developer" warning khatam nahi hoti. Device par Play Protect test zaroori hai.
- **"Gallery" source label:** abhi Gallery tab MediaStore ki poori photos/videos dikhata hai (DCIM, Pictures, Download, Movies tak seemit nahi). User confirmation ka intezar hai ke yeh label kya ho.
- **Sirf media, documents nahi:** gallery scan sirf photos aur videos lata hai. Documents/other files sirf sideload folder walk mein aate hain, wo bhi device par test nahi hue.
- **Cutline:** yeh is repo mein nahi hai aur is test matrix ka hissa nahi.

## Device test checklist (user ya QA ke liye)

1. Fresh install karein. Onboarding dikhna chahiye. App band karke dobara kholein: Onboarding nahi dikhna chahiye.
2. Storage access grant karein. Status row "Granted" dikhaye.
3. Photo Recovery scan chalayein. Gallery ki photos/videos Results mein date aur category groups mein aayein.
4. Video item kholein, play hona chahiye. Photo item kholein, image dikhni chahiye.
5. Share se ek photo bhejein. Share sheet khulni chahiye.
6. Select karke Restore chalayein. Result dialog mein copied/failed count sahi ho.
7. SMS backup XML import karein. App band karke dobara kholein: Analysis/Home par import dikhna chahiye.
8. Play Protect ka warning check karein: install ke waqt kya dikhta hai, screenshot save karein.
