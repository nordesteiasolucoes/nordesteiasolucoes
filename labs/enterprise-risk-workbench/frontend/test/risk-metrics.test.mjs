import test from 'node:test';
import assert from 'node:assert/strict';
import {metrics,filterRisks} from '../src/app/risk-metrics.ts';
const rows = [
  {id:'1',title:'Ventilation review',severity:'HIGH',status:'OPEN'},
  {id:'2',title:'Training follow-up',severity:'MEDIUM',status:'MITIGATED'},
  {id:'3',title:'Inspection',severity:'HIGH',status:'MITIGATED'}
];
test('derives counts from the current data',()=>assert.deepEqual(metrics(rows),{total:3,open:1,highOpen:1,mitigated:2}));
test('empty input returns zero counts',()=>assert.deepEqual(metrics([]),{total:0,open:0,highOpen:0,mitigated:0}));
test('combined query and severity',()=>assert.deepEqual(filterRisks(rows,'  VENTilation ','HIGH').map(r=>r.id),['1']));
test('all severity and no query keeps rows',()=>assert.deepEqual(filterRisks(rows,'','ALL'),rows));
test('severity-only filter',()=>assert.deepEqual(filterRisks(rows,'','MEDIUM').map(r=>r.id),['2']));
test('no match returns empty',()=>assert.deepEqual(filterRisks(rows,'unknown','ALL'),[]));
