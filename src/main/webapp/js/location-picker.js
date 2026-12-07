(function () {
  'use strict';

  /* ------------------------------------------------------------------ *
   * Configuration
   * ------------------------------------------------------------------ */
  var CONFIG = {
    photonBase: 'https://photon.komoot.io',
    searchLimit: 6,
    minChars: 3,
    debounceMs: 450,          // wait after the last keystroke before searching
    reverseDebounceMs: 400,   // wait after the last click/drag before reverse geocoding
    selectedZoom: 16,
    tileUrl: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
    tileAttribution:
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    cacheSize: 50
  };

  /* ------------------------------------------------------------------ *
   * Geocoder provider (Photon).
   * To switch provider, define window.LocationPickerGeocoder BEFORE this
   * script runs, with the same two methods:
   *   search(query, signal)   -> Promise<[{lat, lng, label, bounds?}]>
   *   reverse(lat, lng, signal) -> Promise<{label} | null>
   * ------------------------------------------------------------------ */
  function fetchJson(url, signal) {
    return fetch(url, { signal: signal, headers: { Accept: 'application/json' } })
      .then(function (res) {
        if (!res.ok) { throw new Error('HTTP ' + res.status); }
        return res.json();
      });
  }

  function buildLabel(p) {
    var street = [p.street, p.housenumber].filter(Boolean).join(' ');
    var parts = [p.name, street, p.district, p.city, p.state, p.country];
    var seen = {};
    var out = [];
    parts.forEach(function (part) {
      if (part && !seen[part]) { seen[part] = true; out.push(part); }
    });
    return out.join(', ');
  }

  function featureToPlace(f) {
    var c = f && f.geometry && f.geometry.coordinates;
    if (!Array.isArray(c) || c.length < 2) { return null; }
    var lng = Number(c[0]);
    var lat = Number(c[1]);
    if (!isFinite(lat) || !isFinite(lng)) { return null; }

    var props = f.properties || {};
    var place = { lat: lat, lng: lng, label: buildLabel(props) };
    if (!place.label) { place.label = lat.toFixed(5) + ', ' + lng.toFixed(5); }

    // Photon extent: [minLon, maxLat, maxLon, minLat]
    var e = props.extent;
    if (Array.isArray(e) && e.length === 4 && e.every(isFinite)) {
      place.bounds = [[e[3], e[0]], [e[1], e[2]]];
    }
    return place;
  }

  var photonGeocoder = {
    search: function (query, signal) {
      var url = CONFIG.photonBase + '/api/?q=' + encodeURIComponent(query) +
                '&limit=' + CONFIG.searchLimit;
      return fetchJson(url, signal).then(function (data) {
        var features = (data && data.features) || [];
        return features.map(featureToPlace).filter(Boolean);
      });
    },
    reverse: function (lat, lng, signal) {
      var url = CONFIG.photonBase + '/reverse?lat=' + encodeURIComponent(lat) +
                '&lon=' + encodeURIComponent(lng) + '&limit=1';
      return fetchJson(url, signal).then(function (data) {
        var features = (data && data.features) || [];
        return features.length ? featureToPlace(features[0]) : null;
      });
    }
  };

  function geocoder() {
    return window.LocationPickerGeocoder || photonGeocoder;
  }

  /* ------------------------------------------------------------------ *
   * Small shared search cache (avoids repeating identical requests)
   * ------------------------------------------------------------------ */
  var searchCache = new Map();
  function cacheGet(key) { return searchCache.get(key); }
  function cacheSet(key, value) {
    if (searchCache.size >= CONFIG.cacheSize) {
      searchCache.delete(searchCache.keys().next().value);
    }
    searchCache.set(key, value);
  }

  function round6(n) { return Math.round(n * 1e6) / 1e6; }

  function validCoords(lat, lng) {
    return isFinite(lat) && isFinite(lng) &&
           lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
  }

  /* ------------------------------------------------------------------ *
   * One picker instance
   * ------------------------------------------------------------------ */
  function initPicker(root) {
    if (root.dataset.lpReady === 'true') { return; }
    if (typeof L === 'undefined') {
      console.error('Leaflet is not loaded; location picker cannot start.');
      return;
    }
    root.dataset.lpReady = 'true';

    function role(name) { return root.querySelector('[data-role="' + name + '"]'); }

    var els = {
      search: role('search'),
      spinner: role('spinner'),
      results: role('results'),
      status: role('status'),
      mapEl: role('map'),
      selectedText: role('selected-text'),
      clear: role('clear'),
      error: role('error'),
      lat: role('lat'),
      lng: role('lng')
    };
    var form = root.closest('form');

    var marker = null;
    var searchTimer = null, searchAbort = null, searchSeq = 0;
    var reverseTimer = null, reverseAbort = null, reverseSeq = 0;
    var items = [];
    var activeIndex = -1;

    /* ---------- map ---------- */
    var centerLat = parseFloat(root.dataset.centerLat);
    var centerLng = parseFloat(root.dataset.centerLng);
    var zoom = parseInt(root.dataset.zoom, 10);
    if (!validCoords(centerLat, centerLng)) { centerLat = 20; centerLng = 0; }
    if (!isFinite(zoom)) { zoom = 2; }

    var map = L.map(els.mapEl, {
      center: [centerLat, centerLng],
      zoom: zoom,
      minZoom: 2,
      worldCopyJump: true
    });
    L.tileLayer(CONFIG.tileUrl, {
      maxZoom: 19,
      attribution: CONFIG.tileAttribution
    }).addTo(map);

    // Keep the map correct if its container is resized or becomes visible later.
    setTimeout(function () { map.invalidateSize(); }, 0);
    if ('ResizeObserver' in window) {
      new ResizeObserver(function () { map.invalidateSize(); }).observe(els.mapEl);
    }

    map.on('click', function (e) {
      hideResults();
      var p = e.latlng.wrap();
      setLocation(p.lat, p.lng, {});
    });

    /* ---------- UI helpers ---------- */
    function setStatus(msg, isError) {
      els.status.textContent = msg || '';
      els.status.hidden = !msg;
      els.status.classList.toggle('lp-status-error', !!isError);
    }

    function setSpinner(on) { els.spinner.hidden = !on; }

    function showError(msg) {
      els.error.textContent = msg;
      els.error.hidden = false;
      root.classList.add('lp-invalid');
    }

    function clearError() {
      els.error.textContent = '';
      els.error.hidden = true;
      root.classList.remove('lp-invalid');
    }

    function showSelected(text) {
      var has = !!text;
      els.selectedText.textContent = has ? text : 'No location selected';
      els.selectedText.classList.toggle('lp-empty', !has);
      els.clear.hidden = !has;
    }

    function coordText(lat, lng) {
      return lat.toFixed(5) + ', ' + lng.toFixed(5);
    }

    function hasSelection() {
      if (els.lat.value.trim() === '' || els.lng.value.trim() === '') { return false; }
      return validCoords(Number(els.lat.value), Number(els.lng.value));
    }

    /* ---------- single source of truth for the selection ---------- */
    function setLocation(lat, lng, opts) {
      opts = opts || {};
      lat = round6(lat);
      lng = round6(lng);
      var ll = L.latLng(lat, lng);

      if (!marker) {
        marker = L.marker(ll, { draggable: true, title: 'Drag to adjust the location' })
          .addTo(map);
        marker.on('dragend', function () {
          var p = marker.getLatLng().wrap();
          setLocation(p.lat, p.lng, {});
        });
      } else {
        marker.setLatLng(ll);
      }

      els.lat.value = String(lat);
      els.lng.value = String(lng);
      clearError();

      if (opts.bounds) {
        map.fitBounds(opts.bounds, { maxZoom: CONFIG.selectedZoom });
      } else if (opts.recenter) {
        map.setView(ll, Math.max(map.getZoom(), CONFIG.selectedZoom));
      }

      if (opts.label) {
        // Label already known (came from search): no reverse request needed.
        cancelReverse();
        showSelected(opts.label + ' (' + coordText(lat, lng) + ')');
      } else {
        showSelected('Coordinates: ' + coordText(lat, lng) + ' (looking up address…)');
        scheduleReverse(lat, lng);
      }
    }

    function clearSelection() {
      cancelReverse();
      if (marker) { map.removeLayer(marker); marker = null; }
      els.lat.value = '';
      els.lng.value = '';
      els.search.value = '';
      showSelected('');
      hideResults();
      setStatus('');
    }

    /* ---------- reverse geocoding ---------- */
    function cancelReverse() {
      clearTimeout(reverseTimer);
      if (reverseAbort) { reverseAbort.abort(); reverseAbort = null; }
      reverseSeq++;
    }

    function scheduleReverse(lat, lng) {
      cancelReverse();
      var seq = reverseSeq;
      reverseTimer = setTimeout(function () {
        reverseAbort = new AbortController();
        geocoder().reverse(lat, lng, reverseAbort.signal)
          .then(function (place) {
            if (seq !== reverseSeq) { return; }
            if (place && place.label) {
              els.search.value = place.label;
              showSelected(place.label + ' (' + coordText(lat, lng) + ')');
            } else {
              showSelected('Coordinates: ' + coordText(lat, lng));
            }
          })
          .catch(function (err) {
            if (err && err.name === 'AbortError') { return; }
            if (seq !== reverseSeq) { return; }
            // Fallback: keep the coordinates, just show them.
            showSelected('Coordinates: ' + coordText(lat, lng));
          });
      }, CONFIG.reverseDebounceMs);
    }

    /* ---------- search ---------- */
    function abortSearch() {
      clearTimeout(searchTimer);
      if (searchAbort) { searchAbort.abort(); searchAbort = null; }
      searchSeq++;
      setSpinner(false);
    }

    function onSearchInput() {
      var query = els.search.value.trim();
      abortSearch();
      if (query.length < CONFIG.minChars) {
        hideResults();
        setStatus(query.length ? 'Type at least ' + CONFIG.minChars + ' characters to search.' : '');
        return;
      }
      setStatus('');
      searchTimer = setTimeout(function () { runSearch(query); }, CONFIG.debounceMs);
    }

    function runSearch(query) {
      var key = query.toLowerCase();
      var cached = cacheGet(key);
      if (cached) { renderResults(cached); return; }

      var seq = ++searchSeq;
      searchAbort = new AbortController();
      setSpinner(true);

      geocoder().search(query, searchAbort.signal)
        .then(function (places) {
          if (seq !== searchSeq) { return; }   // a newer search replaced this one
          cacheSet(key, places);
          renderResults(places);
        })
        .catch(function (err) {
          if (err && err.name === 'AbortError') { return; }
          if (seq !== searchSeq) { return; }
          hideResults();
          setStatus('Location search is unavailable right now. You can still click on the map.', true);
        })
        .then(function () {
          if (seq === searchSeq) { setSpinner(false); }
        });
    }

    function renderResults(places) {
      els.results.innerHTML = '';
      items = [];
      activeIndex = -1;

      if (!places.length) {
        hideResults();
        setStatus('No results found. Try another search or click on the map.');
        return;
      }
      setStatus('');

      places.forEach(function (place, i) {
        var li = document.createElement('li');
        li.className = 'lp-result';
        li.id = els.results.id + '-opt-' + i;
        li.setAttribute('role', 'option');
        li.textContent = place.label;
        li.addEventListener('mousedown', function (e) { e.preventDefault(); });
        li.addEventListener('click', function () { selectPlace(place); });
        els.results.appendChild(li);
        items.push({ el: li, place: place });
      });

      els.results.hidden = false;
      els.search.setAttribute('aria-expanded', 'true');
    }

    function hideResults() {
      els.results.hidden = true;
      els.search.setAttribute('aria-expanded', 'false');
      els.search.removeAttribute('aria-activedescendant');
      activeIndex = -1;
    }

    function setActive(index) {
      if (!items.length) { return; }
      if (activeIndex >= 0) { items[activeIndex].el.classList.remove('lp-active'); }
      activeIndex = (index + items.length) % items.length;
      var cur = items[activeIndex].el;
      cur.classList.add('lp-active');
      els.search.setAttribute('aria-activedescendant', cur.id);
      cur.scrollIntoView({ block: 'nearest' });
    }

    function selectPlace(place) {
      abortSearch();
      hideResults();
      setStatus('');
      els.search.value = place.label;
      setLocation(place.lat, place.lng, {
        label: place.label,
        bounds: place.bounds,
        recenter: !place.bounds
      });
    }

    function onSearchKeydown(e) {
      var open = !els.results.hidden && items.length > 0;
      if (e.key === 'ArrowDown' && open) {
        e.preventDefault(); setActive(activeIndex + 1);
      } else if (e.key === 'ArrowUp' && open) {
        e.preventDefault(); setActive(activeIndex - 1);
      } else if (e.key === 'Enter') {
        e.preventDefault();   // never submit the form from the search box
        if (open) { selectPlace(items[activeIndex >= 0 ? activeIndex : 0].place); }
      } else if (e.key === 'Escape') {
        hideResults();
      }
    }

    /* ---------- events ---------- */
    els.search.addEventListener('input', onSearchInput);
    els.search.addEventListener('keydown', onSearchKeydown);
    els.clear.addEventListener('click', clearSelection);
    document.addEventListener('click', function (e) {
      if (!root.contains(e.target)) { hideResults(); }
    });

    if (form) {
      form.addEventListener('submit', function (e) {
        if (!hasSelection()) {
          e.preventDefault();
          showError('Please select a location on the map before submitting.');
          root.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
      });
    }

    /* ---------- restore a previous selection (e.g. after a server error) ---------- */
    if (hasSelection()) {
      var initLat = Number(els.lat.value);
      var initLng = Number(els.lng.value);
      setLocation(initLat, initLng, { recenter: true });
    } else {
      showSelected('');
    }

    // Small public API per instance
    root.locationPicker = {
      setLocation: function (lat, lng) { setLocation(Number(lat), Number(lng), { recenter: true }); },
      clear: clearSelection,
      hasSelection: hasSelection
    };
  }

  /* ------------------------------------------------------------------ *
   * Bootstrap: initialise every picker found on the page
   * ------------------------------------------------------------------ */
  function initAll() {
    var roots = document.querySelectorAll('[data-location-picker]');
    for (var i = 0; i < roots.length; i++) { initPicker(roots[i]); }
  }

  window.LocationPicker = { init: initAll };

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initAll);
  } else {
    initAll();
  }
})();