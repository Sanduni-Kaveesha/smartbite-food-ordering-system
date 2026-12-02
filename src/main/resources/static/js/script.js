/*
 * Smart-Bite - small UX helpers.
 * JavaScript here only improves the experience. Every important rule (prices,
 * totals, availability, ownership, validation) is enforced again on the server.
 */
document.addEventListener('DOMContentLoaded', function () {
  'use strict';

  // ----- Mobile navigation menu -----
  var navToggle = document.querySelector('[data-nav-toggle]');
  var mainNav = document.getElementById('main-nav');
  if (navToggle && mainNav) {
    navToggle.addEventListener('click', function () {
      var open = mainNav.classList.toggle('is-open');
      navToggle.setAttribute('aria-expanded', open ? 'true' : 'false');
    });
  }

  // ----- Confirmation dialogs: <form data-confirm="Are you sure?"> -----
  document.addEventListener('submit', function (event) {
    var message = event.target.getAttribute && event.target.getAttribute('data-confirm');
    if (message && !window.confirm(message)) {
      event.preventDefault();
    }
  });

  // ----- Show / hide a panel: <button data-toggle-target="#id"> -----
  document.querySelectorAll('[data-toggle-target]').forEach(function (button) {
    button.addEventListener('click', function () {
      var panel = document.querySelector(button.getAttribute('data-toggle-target'));
      if (!panel) { return; }
      panel.hidden = !panel.hidden;
      button.setAttribute('aria-expanded', panel.hidden ? 'false' : 'true');
      if (!panel.hidden) {
        // A map created while hidden has no size yet - tell Leaflet to re-measure it.
        window.dispatchEvent(new Event('resize'));
        panel.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
      }
    });
  });

  // ----- Filters that apply as soon as they change: <input data-autosubmit> -----
  document.querySelectorAll('[data-autosubmit]').forEach(function (input) {
    input.addEventListener('change', function () {
      if (input.form) { input.form.submit(); }
    });
  });

  // ----- Signup: check the two passwords match before submitting (UX only) -----
  var signupForm = document.querySelector('[data-signup-form]');
  if (signupForm) {
    var password = signupForm.querySelector('#password');
    var confirmField = signupForm.querySelector('#confirmPassword');
    var checkMatch = function () {
      confirmField.setCustomValidity(confirmField.value && confirmField.value !== password.value
        ? 'Passwords do not match.' : '');
    };
    password.addEventListener('input', checkMatch);
    confirmField.addEventListener('input', checkMatch);
    signupForm.addEventListener('submit', function (event) {
      checkMatch();
      if (!signupForm.checkValidity()) {
        event.preventDefault();
        signupForm.reportValidity();
      }
    });
  }
});
