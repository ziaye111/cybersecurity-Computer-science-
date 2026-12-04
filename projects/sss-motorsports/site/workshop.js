const search = document.querySelector('#search');
const more = document.querySelector('#more');
const cards = Array.from(document.querySelectorAll('#cards article'));
let limit = 6;

function updateReviews() {
  const query = search.value.trim().toLocaleLowerCase();
  const matches = cards.filter(card =>
    card.textContent.toLocaleLowerCase().includes(query)
  );
  const visible = new Set(matches.slice(0, limit));
  cards.forEach(card => { card.hidden = !visible.has(card); });
  more.hidden = limit >= matches.length;
  document.querySelector('#results').textContent = matches.length
    ? 'Showing ' + visible.size + ' of ' + matches.length + ' ratings'
    : 'No ratings match. Try another name or repair.';
}
function resetReviews() {
  limit = 6;
  updateReviews();
}
search.addEventListener('input', resetReviews);
more.addEventListener('click', () => {
  limit += 12;
  updateReviews();
});
updateReviews();

const gallery = [
  [3,'Workshop entrance'], [4,'On the hoist'], [17,'In the service bay'],
  [2,'Reception'], [1,'Outside the workshop'], [5,'Under the bonnet'],
  [6,'Engine bay'], [7,'Cheltenham Road frontage'], [8,'Underbody detail'],
  [9,'Under the lift'], [10,'In the repair bay'], [11,'On the workshop floor'],
  [12,'Inside the workshop'], [13,'Wheel assembly'], [14,'Under-bonnet service'],
  [15,'Engine inspection'], [16,'Front door at number 226'], [18,'Vehicle on a lift'],
  [19,'Workshop hoist'], [20,'Mechanical work in progress'], [21,'Inside the service bay']
];
let position = 0;
function movePhoto(direction) {
  position = (position + direction + gallery.length) % gallery.length;
  const [number, label] = gallery[position];
  const photo = document.querySelector('#gallery-photo');
  photo.src = 'photos/workshop-' + String(number).padStart(2, '0') + '.jpg';
  photo.alt = label + ' at SSS Motorsports';
  document.querySelector('#caption').textContent = label;
  document.querySelector('#photo-count').textContent = String(position + 1).padStart(2, '0') + ' / ' + gallery.length;
}
document.querySelector('#next').addEventListener('click', () => movePhoto(1));
document.querySelector('#prev').addEventListener('click', () => movePhoto(-1));
