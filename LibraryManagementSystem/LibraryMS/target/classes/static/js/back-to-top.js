(function () {
  if (document.getElementById('backToTop')) return;

  var btn = document.createElement('button');
  btn.id = 'backToTop';
  btn.type = 'button';
  btn.setAttribute('aria-label', 'Back to top');
  btn.title = 'Back to top';
  btn.innerHTML =
    '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true">' +
    '<path d="M12 5l-7 8h4.5v6h5v-6H19l-7-8z" fill="currentColor"/>' +
    '</svg>';
  // Keep button pinned to the visual viewport so wide tables cannot
  // push it to the far bottom-right and create empty vertical scroll.
  btn.style.position = 'fixed';
  btn.style.right = 'max(1rem, env(safe-area-inset-right, 0px))';
  btn.style.bottom = 'max(1rem, env(safe-area-inset-bottom, 0px))';
  btn.style.left = 'auto';
  btn.style.top = 'auto';
  document.body.appendChild(btn);

  var toggle = function () {
    var y = window.scrollY || document.documentElement.scrollTop || 0;
    btn.classList.toggle('visible', y > 280);
  };

  window.addEventListener('scroll', toggle, { passive: true });
  toggle();
  btn.addEventListener('click', function () {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });
})();
