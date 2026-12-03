const fs = require('fs');
const html = fs.readFileSync(process.argv[2], 'utf8');
const script = html.split('<script>')[1].split('</script>')[0];
const polys = [];
const el = () => ({ setAttribute() {}, textContent: '', onclick: null });
const els = {};
global.document = { getElementById: id => (els[id] = els[id] || el()) };
global.JXG = { COORDS_BY_USER: 1, JSXGraph: { initBoard: () => ({
  create: (type, args, attrs) => { const o = { type, args, attrs, on() {}, setAttribute() {}, X: () => 0, Y: () => 0 }; if (type === 'polygon') polys.push(o); return o; },
  removeObject: o => { const i = polys.indexOf(o); if (i >= 0) polys.splice(i, 1); },
  suspendUpdate() {}, unsuspendUpdate() {}, update() {} }) } };
eval(script);
module.exports = { polys, els };
function area(v) { let a = 0; for (let i = 0; i < v.length; i++) { const p = v[i], q = v[(i + 1) % v.length]; a += p[0] * q[1] - q[0] * p[1]; } return Math.abs(a) / 2; }
const tri = Math.sqrt(3) / 4;
function report(label) {
  const by = {};
  for (const p of polys) { const c = p.attrs.fillColor; const n = Math.round(area(p.args) / tri); by[c] = by[c] || { pieces: 0, tris: 0, sizes: {} }; by[c].pieces++; by[c].tris += n; by[c].sizes[n] = (by[c].sizes[n] || 0) + 1; }
  console.log(label, JSON.stringify(by));
  // coverage: sample each unit triangle centroid inside the 8 hexagons exactly once
  const inside = (pt, v) => { let s = 0; for (let i = 0; i < v.length; i++) { const a = v[i], b = v[(i + 1) % v.length]; const cr = (b[0] - a[0]) * (pt[1] - a[1]) - (b[1] - a[1]) * (pt[0] - a[0]); if (Math.abs(cr) < 1e-9) return null; s += cr > 0 ? 1 : -1; } return Math.abs(s) === v.length; };
  let bad = 0, total = 0;
  const S3 = Math.sqrt(3);
  for (let n = -6; n < 20; n++) for (let m = -10; m < 20; m++) {
    const x = m + n / 2, y = n * S3 / 2;
    for (const t of [[[x, y], [x + 1, y], [x + 0.5, y + S3 / 2]], [[x + 1, y], [x + 1.5, y + S3 / 2], [x + 0.5, y + S3 / 2]]]) {
      const c = [(t[0][0] + t[1][0] + t[2][0]) / 3, (t[0][1] + t[1][1] + t[2][1]) / 3];
      const hits = polys.filter(p => inside(c, p.args)).length;
      if (hits > 1) bad++;
      if (hits === 1) total++;
    }
  }
  console.log(label, 'covered unit triangles', total, 'overlaps', bad);
}
report('A');
els.pB.onclick.call(els.pB);
report('B');
