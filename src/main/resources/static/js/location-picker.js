/*
 * Smart-Bite delivery location picker (Leaflet + OpenStreetMap).
 *
 * This is the ONLY file that knows which map provider is used. To switch to
 * another provider later, replace the tile layer, searchAddress() and
 * reverseGeocode() below - no Java or HTML needs to change.
 *
 * It looks for  <div data-location-picker data-lat-input="#lat" data-lng-input="#lng"
 * data-address-input="#address"> (see templates/fragments/location-picker.html),
 * writes the chosen latitude / longitude into the two hidden inputs, and can
 * fill the readable address field. The server validates the values again.
 */
(function () {
  'use strict';

  var DEFAULT_CENTER = [6.9271, 79.8612];   // Colombo
  var DEFAULT_ZOOM = 12;
  var PIN_ZOOM = 16;
  var GEOCODER = 'https://nominatim.openstreetmap.org';

  function isValidCoordinate(lat, lng) {
    return isFinite(lat) && isFinite(lng) && Math.abs(lat) <= 90 && Math.abs(lng) <= 180;
  }

  function initPicker(root) {
    var latInput = document.querySelector(root.getAttribute('data-lat-input'));
    var lngInput = document.querySelector(root.getAttribute('data-lng-input'));
    var addressInput = document.querySelector(root.getAttribute('data-address-input'));
    var mapElement = root.querySelector('[data-location-map]');
    var statusElement = root.querySelector('[data-location-status]');
    var addressLabel = root.querySelector('[data-location-address-label]');
    var searchInput = root.querySelector('[data-location-search]');
    var searchButton = root.querySelector('[data-location-search-btn]');
    var gpsButton = root.querySelector('[data-location-gps]');
    var clearButton = root.querySelector('[data-location-clear]');
    if (!latInput || !lngInput || !mapElement) { return; }

    if (typeof L === 'undefined') {
      statusElement.textContent = 'The map could not be loaded. You can still type your address.';
      return;
    }

    var map = L.map(mapElement).setView(DEFAULT_CENTER, DEFAULT_ZOOM);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    var marker = null;
    var lookupId = 0;   // makes sure only the latest pin's address is used

    function setStatus(isSet) {
      statusElement.textContent = isSet
        ? '📍 Location selected (' + parseFloat(latInput.value).toFixed(5) + ', ' + parseFloat(lngInput.value).toFixed(5) + ')'
        : 'No map location selected.';
      statusElement.classList.toggle('is-set', isSet);
    }

    function placeMarker(lat, lng) {
      if (marker) {
        marker.setLatLng([lat, lng]);
      } else {
        marker = L.marker([lat, lng], { draggable: true }).addTo(map);
        marker.on('dragend', function () {
          var p = marker.getLatLng();
          selectLocation(p.lat, p.lng, false);
        });
      }
    }

    function selectLocation(lat, lng, moveMap, knownAddress) {
      if (!isValidCoordinate(lat, lng)) { return; }
      latInput.value = lat.toFixed(6);
      lngInput.value = lng.toFixed(6);
      placeMarker(lat, lng);
      if (moveMap) { map.setView([lat, lng], Math.max(map.getZoom(), PIN_ZOOM)); }
      setStatus(true);
      if (knownAddress) { lookupId++; showAddress(knownAddress); } else { reverseGeocode(lat, lng); }
    }

    // Shows the pinned location's address AND puts it in the address box,
    // replacing whatever was there. The customer can still edit it afterwards.
    function showAddress(text) {
      addressLabel.textContent = text ? 'Selected address: ' + text : '';
      if (addressInput && text) {
        addressInput.value = text.substring(0, 255);
      }
    }

    function clearLocation() {
      lookupId++;
      latInput.value = '';
      lngInput.value = '';
      if (marker) { map.removeLayer(marker); marker = null; }
      addressLabel.textContent = '';
      setStatus(false);
    }

    // ----- provider-specific calls (OpenStreetMap Nominatim) -----
    function reverseGeocode(lat, lng) {
      var thisLookup = ++lookupId;
      var url = GEOCODER + '/reverse?format=jsonv2&accept-language=en&lat=' + lat + '&lon=' + lng;
      fetch(url).then(function (r) { return r.json(); }).then(function (data) {
        if (thisLookup !== lookupId) { return; }   // a newer pin was placed meanwhile
        showAddress(data && data.display_name ? data.display_name : '');
      }).catch(function () {
        if (thisLookup !== lookupId) { return; }
        addressLabel.textContent = 'Pin saved. (The street name could not be looked up right now.)';
      });
    }

    function searchAddress(query) {
      var url = GEOCODER + '/search?format=jsonv2&accept-language=en&limit=1&q=' + encodeURIComponent(query);
      return fetch(url).then(function (r) { return r.json(); });
    }

    // ----- user actions -----
    map.on('click', function (event) {
      selectLocation(event.latlng.lat, event.latlng.lng, false);
    });

    function runSearch() {
      var query = searchInput.value.trim();
      if (!query) { return; }
      statusElement.textContent = 'Searching…';
      searchAddress(query).then(function (results) {
        if (!results || !results.length) {
          statusElement.textContent = 'No place found for "' + query + '". Try another search or click the map.';
          return;
        }
        var hit = results[0];
        selectLocation(parseFloat(hit.lat), parseFloat(hit.lon), true, hit.display_name);
      }).catch(function () {
        statusElement.textContent = 'Search is not available right now. You can click the map instead.';
      });
    }
    searchButton.addEventListener('click', runSearch);
    searchInput.addEventListener('keydown', function (event) {
      if (event.key === 'Enter') { event.preventDefault(); runSearch(); }   // do not submit the page form
    });

    gpsButton.addEventListener('click', function () {
      if (!navigator.geolocation) {
        statusElement.textContent = 'Your browser cannot share your location.';
        return;
      }
      statusElement.textContent = 'Finding your location…';
      navigator.geolocation.getCurrentPosition(function (position) {
        selectLocation(position.coords.latitude, position.coords.longitude, true);
      }, function () {
        setStatus(isValidCoordinate(parseFloat(latInput.value), parseFloat(lngInput.value)));
        addressLabel.textContent = 'We could not get your location. Please click the map instead.';
      });
    });

    clearButton.addEventListener('click', clearLocation);

    // ----- start: show an already-saved location -----
    var startLat = parseFloat(latInput.value);
    var startLng = parseFloat(lngInput.value);
    if (isValidCoordinate(startLat, startLng) && latInput.value !== '' && lngInput.value !== '') {
      placeMarker(startLat, startLng);
      map.setView([startLat, startLng], PIN_ZOOM);
      setStatus(true);
    } else {
      setStatus(false);
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-location-picker]').forEach(initPicker);
  });
})();
