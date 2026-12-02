(function () {
  document.querySelectorAll('.modal').forEach(function (modal) {
    document.body.appendChild(modal);
  });

  document.querySelectorAll('.toast').forEach(function (toast) {
    bootstrap.Toast.getOrCreateInstance(toast).show();
  });

  const modal = document.getElementById('confirmModal');
  let onAccept = null;

  window.peritosConfirm = function (options) {
    if (!modal) {
      options.accept();
      return;
    }
    document.getElementById('confirmTitle').textContent = options.title;
    document.getElementById('confirmText').textContent = options.text;
    document.getElementById('confirmCancel').textContent = options.cancelText;
    document.getElementById('confirmAccept').textContent = options.acceptText;
    onAccept = options.accept;
    bootstrap.Modal.getOrCreateInstance(modal).show();
  };

  if (modal) {
    document.getElementById('confirmAccept').addEventListener('click', function () {
      const accept = onAccept;
      onAccept = null;
      bootstrap.Modal.getOrCreateInstance(modal).hide();
      if (accept) {
        accept();
      }
    });
  }
})();
