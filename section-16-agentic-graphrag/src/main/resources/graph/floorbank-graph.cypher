MATCH (n) WHERE NOT n:PolicyChunk DETACH DELETE n;
CREATE (:Branch {code: 'FB-MUM-014', name: 'Andheri West', city: 'Mumbai'}),
       (:Branch {code: 'FB-NMU-031', name: 'Vashi', city: 'Navi Mumbai'}),
       (:Branch {code: 'FB-PUN-007', name: 'Koregaon Park', city: 'Pune'});
CREATE (:Product {name: 'Savings Plus', type: 'savings', dailyTransferLimit: 200000}),
       (:Product {name: 'Business Current', type: 'current', dailyTransferLimit: 1000000}),
       (:Product {name: 'Platinum Debit Card', type: 'card', dailyTransferLimit: 100000});
UNWIND [
  {id: 'C1', name: 'Arjun Nair', city: 'Mumbai'},
  {id: 'C2', name: 'Emma Wilson', city: 'Pune'},
  {id: 'C3', name: 'Rohit Sharma', city: 'Navi Mumbai'},
  {id: 'C4', name: 'Grace Taylor', city: 'Mumbai'},
  {id: 'C5', name: 'Karan Mehta', city: 'Navi Mumbai'},
  {id: 'C6', name: 'Oliver Hughes', city: 'Pune'},
  {id: 'C7', name: 'Kavya Reddy', city: 'Mumbai'},
  {id: 'C8', name: 'Daniel Moore', city: 'Navi Mumbai'}] AS c
CREATE (:Customer {id: c.id, name: c.name, city: c.city});
UNWIND [
  {no: 'FB-SAV-1001', owner: 'C1', product: 'Savings Plus', branch: 'FB-MUM-014', status: 'ACTIVE', opened: date('2019-04-02')},
  {no: 'FB-SAV-1002', owner: 'C2', product: 'Savings Plus', branch: 'FB-PUN-007', status: 'ACTIVE', opened: date('2021-08-17')},
  {no: 'FB-SAV-1003', owner: 'C3', product: 'Savings Plus', branch: 'FB-NMU-031', status: 'ACTIVE', opened: date('2020-01-09')},
  {no: 'FB-CUR-2004', owner: 'C4', product: 'Business Current', branch: 'FB-MUM-014', status: 'ACTIVE', opened: date('2018-11-23')},
  {no: 'FB-SAV-1005', owner: 'C5', product: 'Savings Plus', branch: 'FB-NMU-031', status: 'FROZEN', opened: date('2026-11-30')},
  {no: 'FB-SAV-1006', owner: 'C6', product: 'Savings Plus', branch: 'FB-PUN-007', status: 'ACTIVE', opened: date('2026-12-04')},
  {no: 'FB-SAV-1007', owner: 'C7', product: 'Savings Plus', branch: 'FB-MUM-014', status: 'ACTIVE', opened: date('2022-06-14')},
  {no: 'FB-SAV-1008', owner: 'C8', product: 'Savings Plus', branch: 'FB-NMU-031', status: 'ACTIVE', opened: date('2026-12-07')},
  {no: 'FB-SAV-1009', owner: 'C5', product: 'Savings Plus', branch: 'FB-NMU-031', status: 'ACTIVE', opened: date('2026-12-10')}] AS a
MATCH (c:Customer {id: a.owner}), (p:Product {name: a.product}), (b:Branch {code: a.branch})
CREATE (c)-[:OWNS]->(acc:Account {number: a.no, status: a.status, opened: a.opened})
CREATE (acc)-[:OF_PRODUCT]->(p)
CREATE (acc)-[:HELD_AT]->(b);
UNWIND [
  {id: 'DEV-A1', model: 'Pixel 9', users: ['C1']},
  {id: 'DEV-E4', model: 'iPhone 16', users: ['C2']},
  {id: 'DEV-R2', model: 'Galaxy S25', users: ['C3']},
  {id: 'DEV-G9', model: 'iPad Air', users: ['C4']},
  {id: 'DEV-K5', model: 'OnePlus 13', users: ['C7']},
  {id: 'DEV-X7', model: 'Redmi Note 14', users: ['C5', 'C6', 'C8']}] AS d
CREATE (dev:Device {id: d.id, model: d.model})
WITH dev, d
UNWIND d.users AS u
MATCH (c:Customer {id: u})
CREATE (c)-[:USED]->(dev);
CREATE (:Merchant {name: 'QuickMart Grocery', category: 'grocery'}),
       (:Merchant {name: 'GadgetHub Online', category: 'electronics'}),
       (:Merchant {name: 'Lotus Fuel Station', category: 'fuel'});
UNWIND [
  {acc: 'FB-SAV-1001', m: 'QuickMart Grocery', amount: 2350},
  {acc: 'FB-SAV-1007', m: 'QuickMart Grocery', amount: 1180},
  {acc: 'FB-SAV-1003', m: 'Lotus Fuel Station', amount: 3000},
  {acc: 'FB-SAV-1006', m: 'GadgetHub Online', amount: 64999},
  {acc: 'FB-SAV-1008', m: 'GadgetHub Online', amount: 58999}] AS p
MATCH (a:Account {number: p.acc}), (m:Merchant {name: p.m})
CREATE (a)-[:PAID {amount: p.amount, on: date('2026-12-20')}]->(m);
UNWIND [
  {from: 'FB-SAV-1002', to: 'FB-SAV-1006', amount: 85000, at: datetime('2026-12-26T10:02:00+05:30')},
  {from: 'FB-SAV-1006', to: 'FB-SAV-1008', amount: 84000, at: datetime('2026-12-26T10:09:00+05:30')},
  {from: 'FB-SAV-1008', to: 'FB-SAV-1005', amount: 83500, at: datetime('2026-12-26T10:15:00+05:30')},
  {from: 'FB-SAV-1005', to: 'FB-SAV-1009', amount: 83000, at: datetime('2026-12-26T10:21:00+05:30')},
  {from: 'FB-SAV-1001', to: 'FB-SAV-1007', amount: 5000, at: datetime('2026-12-24T19:40:00+05:30')},
  {from: 'FB-CUR-2004', to: 'FB-SAV-1003', amount: 42000, at: datetime('2026-12-22T11:05:00+05:30')}] AS t
MATCH (f:Account {number: t.from}), (d:Account {number: t.to})
CREATE (f)-[:TRANSFERRED {amount: t.amount, at: t.at}]->(d);
