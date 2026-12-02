(function () {
  if (document.getElementById('backToTop')) return;

  var btn = document.createElement('button');
  btn.id = 'backToTop';
  btn.type = 'button';
  btn.setAttribute('aria-label', 'Back to top');
  btn.title = 'Back to top';
  btn.innerHTML =
    '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true">' +
    '<path d="M6 14l6-6 6 6" stroke="currentColor" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>' +
    '<path d="M12 8v11" stroke="currentColor" stroke-width="3.2" stroke-linecap="round"/>' +
    '</svg>';
  btn.style.position = 'fixed';
  btn.style.right = 'max(1rem, env(safe-area-inset-right, 0px))';
  btn.style.bottom = 'max(1rem, env(safe-area-inset-bottom, 0px))';
  btn.style.left = 'auto';
  btn.style.top = 'auto';
  document.body.appendChild(btn);

  var SHOW_AFTER = 320; // appear after enough scroll, like typical sites/apps

  var toggle = function () {
    var y = window.scrollY || document.documentElement.scrollTop || 0;
    btn.classList.toggle('visible', y > SHOW_AFTER);
  };

  window.addEventListener('scroll', toggle, { passive: true });
  toggle();
  btn.addEventListener('click', function () {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });
})();
