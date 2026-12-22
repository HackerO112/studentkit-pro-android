var e=`<!doctype html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=5.0, viewport-fit=cover" />
    <title>StudentKit Pro+</title>
    <script>
      (function () {
        var B = window.AndroidBridge;
        if (B) {
          document.documentElement.classList.add('apk-mode');
          try {
            var dumped = B.getAllStorageJson();
            if (dumped) {
              var obj = JSON.parse(dumped);
              Object.keys(obj).forEach(function (k) {
                localStorage.setItem('skp:' + k, JSON.stringify(obj[k]));
              });
            }
          } catch (e) {}
          try {
            var th = localStorage.getItem('skp:theme');
            if (th && JSON.parse(th) === 'dark') {
              document.documentElement.classList.add('dark');
            }
          } catch (e) {}
          window.__skpSetDark = function (isDark) {
            document.documentElement.classList.toggle('dark', !!isDark);
            try { localStorage.setItem('skp:theme', JSON.stringify(isDark ? 'dark' : 'light')); } catch (e) {}
          };
          if (!navigator.clipboard) navigator.clipboard = {};
          var origWrite = navigator.clipboard.writeText ? navigator.clipboard.writeText.bind(navigator.clipboard) : null;
          navigator.clipboard.writeText = function (text) {
            try { B.copyToClipboard(String(text || '')); return Promise.resolve(); }
            catch (e) { return origWrite ? origWrite(text) : Promise.reject(e); }
          };
          window.print = function () {
            try { B.printCurrentPage(document.title || 'StudentKit Pro+'); } catch (e) {}
          };
          var origOpen = window.open;
          window.open = function (url, target) {
            if (!url && (target === '_blank' || !target)) {
              var buf = '';
              var fakeWin = {
                document: {
                  write: function (s) { buf += String(s || ''); },
                  writeln: function (s) { buf += String(s || '') + '\\n'; },
                  close: function () {},
                  open: function () {}
                },
                print: function () {
                  try { B.printHtml(buf, document.title || 'StudentKit Export'); } catch (e) {}
                },
                focus: function () {},
                close: function () {}
              };
              return fakeWin;
            }
            return origOpen ? origOpen.apply(window, arguments) : null;
          };
          if (!window.SpeechRecognition && !window.webkitSpeechRecognition && B.startSpeechRecognition) {
            var activeRec = null;
            window.__skpOnSpeechResult = function (finalText, interimText, err, ended) {
              if (!activeRec) return;
              if (err && activeRec.onerror) activeRec.onerror({ error: err });
              if ((finalText || interimText) && activeRec.onresult) {
                var results = [];
                if (finalText) results.push({ isFinal: true, 0: { transcript: finalText } });
                if (interimText) results.push({ isFinal: false, 0: { transcript: interimText } });
                activeRec.onresult({ resultIndex: 0, results: results });
              }
              if (ended && activeRec.onend) activeRec.onend();
            };
            window.SpeechRecognition = function () {
              this.lang = 'en-IN';
              this.continuous = true;
              this.interimResults = true;
              this.start = function () {
                activeRec = this;
                B.startSpeechRecognition(this.lang || 'en-IN');
              };
              this.stop = function () {
                B.stopSpeechRecognition();
                if (this.onend) this.onend();
              };
            };
          }
          window.addEventListener('DOMContentLoaded', function () {
            try {
              if (!('speechSynthesis' in window) || !speechSynthesis.getVoices || speechSynthesis.getVoices().length === 0) {
                window.__skpNativeTts = true;
              }
            } catch (e) {}
          });
        }
      })();
    <\/script>
  </head>
  <body>
    <div id="root"></div>
    <script type="module" src="/src/main.tsx"><\/script>
  </body>
</html>
`;export{e as default};