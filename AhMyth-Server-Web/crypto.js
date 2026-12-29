// AES-128-CBC — must match SecurityManager.java on the Android client
const crypto = require('crypto');

const KEY = Buffer.from('AhMythV2AesKey12', 'utf8'); // 16 bytes
const IV  = Buffer.from('AhMythV2InitVec1', 'utf8'); // 16 bytes

function enc(json) {
    const cipher = crypto.createCipheriv('aes-128-cbc', KEY, IV);
    return Buffer.concat([cipher.update(json, 'utf8'), cipher.final()]).toString('base64');
}

function dec(b64) {
    try {
        const decipher = crypto.createDecipheriv('aes-128-cbc', KEY, IV);
        return Buffer.concat([decipher.update(Buffer.from(b64, 'base64')), decipher.final()]).toString('utf8');
    } catch (e) {
        return null;
    }
}

module.exports = { enc, dec };