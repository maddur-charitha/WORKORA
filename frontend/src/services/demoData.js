export const categories = ['Events & hospitality','Retail','Logistics','Food service','Office support','Other'];
export const shifts = ['Morning','Afternoon','Evening','Night','Flexible','Weekend'];
export const types = ['Part-time','Temporary','Single shift','Contract'];
export const statusOptions = ['APPLIED','UNDER_REVIEW','SHORTLISTED','HIRED','REJECTED'];
export const demoData = {
 users:[
 {id:1,fullName:'Meera Rao',email:'worker@workora.test',phone:'',role:'worker',status:'ACTIVE'},
 {id:2,fullName:'Arjun Sharma',email:'employer@workora.test',phone:'',role:'employer',companyName:'Gather Events',companySize:'11–50',status:'ACTIVE'},
 {id:3,fullName:'Platform Administrator',email:'admin@workora.test',role:'admin',status:'ACTIVE'},
 {id:4,fullName:'Nikhil Reddy',email:'nikhil@workora.test',role:'worker',status:'ACTIVE'},
 {id:5,fullName:'Asha Patel',email:'asha@workora.test',role:'worker',status:'ACTIVE'}],
 profiles:[
 {id:1,userId:1,fullName:'Meera Rao',title:'Event support associate',skills:'Crowd management, Customer service, Communication',experience:'1 year',availability:'Weekend',location:'Hyderabad',hourlyRate:220,bio:'Reliable and comfortable working at busy events.'},
 {id:2,userId:4,fullName:'Nikhil Reddy',title:'Warehouse assistant',skills:'Inventory, Packing, Teamwork',experience:'2 years',availability:'Morning',location:'Hyderabad',hourlyRate:180,bio:'Experienced in logistics and inventory.'},
 {id:3,userId:5,fullName:'Asha Patel',title:'Guest experience assistant',skills:'Customer service, Communication, Crowd management',experience:'1 year',availability:'Evening',location:'Hyderabad',hourlyRate:250,bio:'Enjoy helping guests and supporting event teams.'}],
 jobs:[
 {id:1,employerId:2,employerName:'Gather Events',title:'Event crowd support staff',category:'Events & hospitality',description:'Help guests find their way, coordinate queues and support the event team at a weekend exhibition. Briefing and refreshments provided.',location:'Madhapur, Hyderabad',jobType:'Single shift',hourlyRate:250,duration:'2 days',shifts:'Weekend',requiredSkills:'Crowd management, Communication, Customer service',status:'OPEN',createdAt:'2026-12-25'},
 {id:2,employerId:2,employerName:'Gather Events',title:'Guest registration assistant',category:'Events & hospitality',description:'Welcome attendees, check registrations and assist with event coordination.',location:'Gachibowli, Hyderabad',jobType:'Part-time',hourlyRate:220,duration:'1 week',shifts:'Morning',requiredSkills:'Communication, Customer service',status:'OPEN',createdAt:'2026-12-24'},
 {id:3,employerId:2,employerName:'Gather Events',title:'Pop-up retail associate',category:'Retail',description:'Support setup, stock organization and customer enquiries at a pop-up store.',location:'Jubilee Hills, Hyderabad',jobType:'Temporary',hourlyRate:200,duration:'3 days',shifts:'Evening',requiredSkills:'Customer service, Inventory',status:'OPEN',createdAt:'2026-12-23'},
 {id:4,employerId:2,employerName:'Gather Events',title:'Warehouse packing assistant',category:'Logistics',description:'Organize inventory and pack event supplies accurately.',location:'Kukatpally, Hyderabad',jobType:'Part-time',hourlyRate:180,duration:'2 weeks',shifts:'Morning',requiredSkills:'Inventory, Packing, Teamwork',status:'OPEN',createdAt:'2026-12-22'}],
 applications:[{id:1,jobId:2,workerId:1,employerId:2,workerName:'Meera Rao',jobTitle:'Guest registration assistant',status:'UNDER_REVIEW',coverNote:'Available for morning shifts.',appliedAt:'2026-12-26'}],
 reports:[{id:1,subject:'Check event listing details',description:'Please confirm the location and shift details before applying.',reporterId:1,jobId:1,status:'OPEN',createdAt:'2026-12-26'}]
};
