// "Descargar" of the digital resolution: builds a Word document (HTML that Word opens with its format)
// from the <template> the page carries with the resolution text, and downloads it.
(function () {
  var STYLE =
    '@page Section1 { size: 8.5in 11in; margin: 1in; } div.Section1 { page: Section1; }' +
    "body { font-family: 'Times New Roman', serif; font-size: 12pt; line-height: 1.5; }" +
    '.head { text-align: center; font-size: 11pt; margin: 0; } .head span { font-size: 10pt; }' +
    'h1 { text-align: center; font-size: 16pt; margin: 18pt 0 4pt; }' +
    '.sub { text-align: center; font-size: 11pt; margin: 0 0 18pt; }' +
    'h2 { font-size: 12pt; margin: 14pt 0 6pt; } .text { text-align: justify; }' +
    '.sign { margin-top: 60pt; text-align: center; font-size: 11pt; }';

  document.addEventListener('click', function (e) {
    var button = e.target.closest('[data-download-doc]');
    if (!button) return;
    var template = document.getElementById(button.getAttribute('data-template'));
    if (!template) return;
    var html = '<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word"'
      + ' xmlns="http://www.w3.org/TR/REC-html40"><head><meta charset="utf-8"><title>' + document.title + '</title>'
      + '<style>' + STYLE + '</style></head><body><div class="Section1">' + template.innerHTML + '</div></body></html>';
    var blob = new Blob(['﻿', html], { type: 'application/msword' });
    var link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = button.getAttribute('data-download-doc');
    document.body.appendChild(link);
    link.click();
    setTimeout(function () { URL.revokeObjectURL(link.href); link.remove(); }, 1000);
  });
})();
