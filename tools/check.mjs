import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

function json(path) {
    return JSON.parse(readFileSync(path, 'utf8'));
}

const dimension = json('dimensions/aether.json');
const objects = new Map();

function loadObject(name) {
    if (objects.has(name)) {
        return objects.get(name);
    }
    const data = readFileSync('objects/' + name + '.iob');
    let at = 0;
    function short() {
        const v = data.readInt16BE(at);
        at += 2;
        return v;
    }
    function integer() {
        const v = data.readInt32BE(at);
        at += 4;
        return v;
    }
    function string() {
        const length = short();
        const v = data.toString('utf8', at, at + length);
        at += length;
        return v;
    }
    const bounds = [integer(), integer(), integer()];
    assert.equal(string(), 'Iris V2 IOB;', name);
    const palette = Array.from({ length: short() }, string);
    const blocks = [];
    const count = integer();
    for (let i = 0; i < count; i++) {
        const xyz = [short(), short(), short()];
        const material = palette[short()];
        assert.ok(material, name + ' has an invalid palette index');
        assert.ok(xyz.every((value, axis) => Math.abs(value) <= bounds[axis] / 2), name);
        blocks.push([...xyz, material]);
    }
    if (name.startsWith('firmament/')) {
        assert.equal(integer(), 0);
        assert.equal(at, data.length);
    }
    objects.set(name, blocks);
    return blocks;
}

const layers = new Set();
for (const region of dimension.regions) {
    const { landBiomes, seaBiomes, shoreBiomes } = json('regions/' + region + '.json');
    for (const id of new Set([...landBiomes, ...seaBiomes, ...shoreBiomes])) {
        const sky = json('biomes/' + id + '.json');
        for (const child of sky.floatingChildBiomes) {
            const biome = json('biomes/' + child.biome + '.json');
            layers.add(child.biome);
            for (const set of [...biome.objects ?? [], ...child.bottomObjectOverrides ?? []]) {
                assert.ok(set.chance > 0 && set.chance <= 1 && set.density >= 1);
                set.place.forEach(loadObject);
            }
        }
    }
}

const terrain = new Map();
const key = (x, y, z) => [x, y, z].join(',');
for (const { object, position } of dimension.staticObjects) {
    for (const [dx, dy, dz, material] of loadObject(object)) {
        const y = position.y + dy;
        assert.ok(y >= dimension.dimensionHeight.min && y < dimension.dimensionHeight.max, object);
        terrain.set(key(position.x + dx, y, position.z + dz), material);
    }
}
function walk(x, y, z) {
    assert.ok(terrain.has(key(x, y, z)), 'Missing floor at ' + key(x, y, z));
    for (const dy of [1, 2]) {
        assert.ok(!terrain.has(key(x, y + dy, z)), 'Blocked path at ' + key(x, y + dy, z));
    }
}
assert.equal(terrain.get(key(8, 202, 8)), 'minecraft:lodestone');
walk(8, 202, 8);
for (let i = 0; i <= 264; i++) {
    const z = 47 + Math.round(14 * i / 24);
    walk(8 - i, 201, z);
    if (i > 0) {
        walk(8 - i, 201, 47 + Math.round(14 * (i - 1) / 24));
    }
}
for (let z = 201; z <= 217; z++) {
    walk(-257, 201, z);
}
for (let x = -257; x >= -280; x--) {
    walk(x, 201, 217);
}
walk(-280, 201, 216);
walk(-280, 201, 215);
for (let i = 0; i <= 18; i++) {
    walk(-280, 201 + Math.min(i, 3), 214 - i);
}
for (let i = 0; i <= 20; i++) {
    walk(384, 202, -304 + i);
}
for (let i = 5; i <= 26; i++) {
    walk(-448, 190, -352 + i);
}
console.log('Verified', layers.size, 'island biomes,', objects.size, 'objects, the dock and three approach paths.');
