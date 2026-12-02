(function () {
  const subjectsButton = document.getElementById('subjectsButton');
  const subjectBoxes = document.querySelectorAll('input[name="subjects"]');

  function showSubjects() {
    const labels = Array.from(subjectBoxes)
      .filter(function (box) { return box.checked; })
      .map(function (box) { return box.dataset.label; });
    subjectsButton.textContent = labels.length ? labels.join(', ') : subjectsButton.dataset.placeholder;
    subjectsButton.classList.toggle('has-value', labels.length > 0);
  }

  subjectBoxes.forEach(function (box) { box.addEventListener('change', showSubjects); });
  showSubjects();

  const input = document.getElementById('documents');
  const zone = document.querySelector('.upload-zone');
  const list = document.getElementById('selectedDocuments');

  function showFiles() {
    list.replaceChildren();
    Array.from(input.files).forEach(function (file) {
      const item = document.createElement('li');
      const icon = document.createElement('i');
      icon.className = 'bi bi-file-earmark-pdf';
      icon.setAttribute('aria-hidden', 'true');
      const name = document.createElement('span');
      name.textContent = file.name;
      const size = document.createElement('small');
      size.textContent = (file.size / (1024 * 1024)).toFixed(1) + ' MB';
      item.append(icon, name, size);
      list.append(item);
    });
  }

  input.addEventListener('change', showFiles);

  ['dragenter', 'dragover'].forEach(function (type) {
    zone.addEventListener(type, function (event) {
      event.preventDefault();
      zone.classList.add('is-dragging');
    });
  });

  ['dragleave', 'drop'].forEach(function (type) {
    zone.addEventListener(type, function (event) {
      event.preventDefault();
      zone.classList.remove('is-dragging');
    });
  });

  zone.addEventListener('drop', function (event) {
    const files = new DataTransfer();
    Array.from(input.files).concat(Array.from(event.dataTransfer.files)).forEach(function (file) {
      files.items.add(file);
    });
    input.files = files.files;
    showFiles();
  });
})();

(function () {
  const expiry = document.getElementById('certificationExpiry');
  const state = document.getElementById('expiryState');
  if (!expiry || !state) {
    return;
  }

  function showState() {
    if (!expiry.value) {
      state.hidden = true;
      return;
    }
    const parts = expiry.value.split('-');
    const date = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const text = parts[2] + '/' + parts[1] + '/' + parts[0];
    const valid = date >= today;
    state.textContent = valid ? state.dataset.valid.replace('{date}', text) : state.dataset.expired.replace('{date}', text);
    state.classList.toggle('is-valid', valid);
    state.classList.toggle('is-expired', !valid);
    state.hidden = false;
  }

  expiry.addEventListener('change', showState);
  expiry.addEventListener('input', showState);
  showState();
})();
