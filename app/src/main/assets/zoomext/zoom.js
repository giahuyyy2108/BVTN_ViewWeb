// Thanh phóng to / thu nhỏ - cùng logic với script Tampermonkey v1.2
(function () {
  'use strict';
  if (window.top !== window || document.getElementById('tm-zoom-bar')) return;

  // Lưu mức zoom theo từng trang (bỏ from/to/refresh để không đổi theo thời gian)
  const KEY = 'tm_zoom_' + location.pathname +
    location.search.replace(/[?&](from|to|refresh)=[^&]*/g, '');
  let z = 1;
  try { z = parseFloat(localStorage.getItem(KEY)) || 1; } catch (e) {}
  let hideTimer;

  // Trang có sơ đồ lớn (SVG/IMG/CANVAS > 40% màn hình) -> zoom riêng sơ đồ
  function findMap() {
    const vp = innerWidth * innerHeight;
    let best = null, bestArea = 0;
    document.querySelectorAll('svg, img, canvas').forEach(el => {
      if (el.closest('#tm-zoom-bar')) return;
      const r = el.getBoundingClientRect();
      const k = parseFloat(el.style.zoom) || 1;
      const a = (r.width / k) * (r.height / k);
      if (a > bestArea) { bestArea = a; best = el; }
    });
    return bestArea > vp * 0.4 ? best : null;
  }

  const bar = document.createElement('div');
  bar.id = 'tm-zoom-bar';
  bar.style.cssText =
    'position:fixed;right:12px;bottom:12px;z-index:2147483647;display:flex;' +
    'gap:6px;align-items:center;background:rgba(0,0,0,.65);padding:6px 8px;' +
    'border-radius:10px;font:16px sans-serif;color:#fff;transition:opacity .4s';

  const btn = (text, fn) => {
    const b = document.createElement('button');
    b.textContent = text;
    b.style.cssText =
      'min-width:44px;height:38px;font-size:18px;border:0;border-radius:6px;' +
      'background:#fff;color:#000;cursor:pointer';
    b.addEventListener('click', e => { e.stopPropagation(); fn(); });
    bar.appendChild(b);
  };

  btn('−', () => { z -= 0.1; apply(); });
  const label = document.createElement('span');
  label.style.cssText = 'min-width:52px;text-align:center';
  bar.appendChild(label);
  btn('+', () => { z += 0.1; apply(); });
  btn('Vừa', fit);
  btn('1:1', () => { z = 1; apply(); });
  document.documentElement.appendChild(bar);

  function show() {
    bar.style.opacity = '1';
    clearTimeout(hideTimer);
    hideTimer = setTimeout(() => (bar.style.opacity = '0'), 3000);
  }

  function apply() {
    z = Math.min(3, Math.max(0.2, Math.round(z * 100) / 100));
    const map = findMap();
    const b = document.body.style;
    if (map) {
      b.zoom = ''; b.width = ''; b.height = '';
      map.style.zoom = z;
    } else {
      b.zoom = z;
      b.width = (100 / z) + 'vw';
      b.height = (100 / z) + 'vh';
      b.overflow = 'auto';
    }
    try { localStorage.setItem(KEY, z); } catch (e) {}
    label.textContent = Math.round(z * 100) + '%';
    show();
  }

  function fit() {
    const map = findMap();
    if (map) {
      map.style.zoom = 1;
      const r = map.getBoundingClientRect();
      z = Math.min((innerWidth - Math.max(0, r.left)) / r.width,
                   (innerHeight - Math.max(0, r.top)) / r.height);
    } else {
      document.body.style.zoom = 1;
      document.body.style.width = '';
      document.body.style.height = '';
      z = Math.min(innerWidth / document.documentElement.scrollWidth,
                   innerHeight / document.documentElement.scrollHeight);
    }
    apply();
  }

  // Phím trên remote / bàn phím
  document.addEventListener('keydown', e => {
    switch (e.key) {
      case '+': case '=': case 'PageUp': case 'ChannelUp':
        z += 0.1; apply(); e.preventDefault(); break;
      case '-': case 'PageDown': case 'ChannelDown':
        z -= 0.1; apply(); e.preventDefault(); break;
      case '0': z = 1; apply(); break;
      case '9': case 'f': case 'F': fit(); break;
      default: show();
    }
  });
  ['click', 'touchstart'].forEach(ev => document.addEventListener(ev, show));

  // Đợi trang/sơ đồ vẽ xong mới áp mức zoom đã lưu
  setTimeout(apply, 1500);
})();
