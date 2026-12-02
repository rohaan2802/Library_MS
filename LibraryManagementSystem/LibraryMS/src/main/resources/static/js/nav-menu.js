(function () {
  function isMobileNav() {
    return window.matchMedia("(max-width: 760px)").matches;
  }

  function setOpen(toggle, nav, open) {
    if (!toggle || !nav) return;
    toggle.setAttribute("aria-expanded", open ? "true" : "false");
    toggle.setAttribute("aria-label", open ? "Close menu" : "Open menu");
    nav.classList.toggle("is-open", open);
    document.body.classList.toggle("nav-open", open);
  }

  function currentToggle() {
    return document.getElementById("navToggle") || document.querySelector(".nav-toggle");
  }

  function currentNav() {
    return document.getElementById("primaryNav") || document.querySelector(".nav-links");
  }

  // Event delegation survives live-updates replacing the header DOM.
  document.addEventListener(
    "click",
    function (event) {
      var toggle = event.target.closest ? event.target.closest(".nav-toggle, #navToggle") : null;
      if (!toggle) return;
      event.preventDefault();
      event.stopPropagation();
      var nav = currentNav();
      var open = toggle.getAttribute("aria-expanded") !== "true";
      setOpen(toggle, nav, open);
    },
    true
  );

  document.addEventListener("keydown", function (event) {
    if (event.key !== "Escape") return;
    setOpen(currentToggle(), currentNav(), false);
  });

  window.addEventListener("resize", function () {
    if (!isMobileNav()) {
      setOpen(currentToggle(), currentNav(), false);
    }
  });

  document.addEventListener("click", function (event) {
    if (!isMobileNav()) return;
    var toggle = currentToggle();
    var nav = currentNav();
    if (!toggle || !nav || toggle.getAttribute("aria-expanded") !== "true") return;
    if (nav.contains(event.target) || toggle.contains(event.target)) return;
    setOpen(toggle, nav, false);
  });
})();
