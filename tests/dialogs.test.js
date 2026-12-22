import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {leaveDialogDetails,resetDialogDetails,deleteRecordingDetails} from '../public/dialogs.js';
test('leave confirmation reports saved XP and exact completed step count',()=>{const session={items:Array(8),index:2,answered:true,xpStart:10};const c=leaveDialogDetails(session,30);assert.deepEqual(c.details,{done:3,total:8,xp:20});assert.equal(c.cancelLabel,'Lanjutkan latihan');assert.equal(leaveDialogDetails({...session,answered:false},10).details.done,2)});
test('destructive dialog copy differentiates recordings and progress',()=>{assert.match(resetDialogDetails().description,/Rekaman suara tetap tersimpan/);assert.match(deleteRecordingDetails('lima').description,/lima/);assert.equal(deleteRecordingDetails().kind,'danger')});
test('browser native confirm calls removed and modal cached',()=>{const app=readFileSync(new URL('../public/app.js',import.meta.url),'utf8'),html=readFileSync(new URL('../public/index.html',import.meta.url),'utf8'),sw=readFileSync(new URL('../public/sw.js',import.meta.url),'utf8');assert.doesNotMatch(app,/\bconfirm\s*\(/);assert.match(html,/<dialog id="confirmation-dialog"/);assert.match(html,/aria-labelledby="confirmation-title"/);assert.match(sw,/\.\/dialogs\.js/)});
