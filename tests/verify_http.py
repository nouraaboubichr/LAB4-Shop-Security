import urllib.request,urllib.error,json,os
base='http://localhost:8080/api'
def req(method,path,code,body=None,token=None):
 h={'Content-Type':'application/json'}
 if token:h['Authorization']='Bearer '+token
 q=urllib.request.Request(base+path,data=json.dumps(body).encode() if body is not None else None,headers=h,method=method)
 try:r=urllib.request.urlopen(q,timeout=5)
 except urllib.error.HTTPError as e:r=e
 with r:
  d=r.read();print(method,path,r.status,flush=True);assert r.status==code,(r.status,code,d)
  return json.loads(d) if d else None
a_pw=os.environ['LAB_ADMIN_PASSWORD'];m_pw=os.environ['LAB_MANAGER_PASSWORD'];u_pw=os.environ['LAB_USER_TEST_PASSWORD']
req('GET','/products',401)
req('GET','/products',401,token='not-a-token')
req('POST','/auth/register',403,{'username':'escalate','email':'escalate@example.test','password':u_pw,'role':'ADMIN'})
for name in ['alice','bob']:
 req('POST','/auth/register',201,{'username':name,'email':name+'@example.test','password':u_pw,'role':'USER'})
req('POST','/auth/login',401,{'username':'alice','password':'invalidpass'})
def login(name,pw):return req('POST','/auth/login',200,{'username':name,'password':pw})['token']
a=login('admin',a_pw);m=login('manager',m_pw);u=login('alice',u_pw);v=login('bob',u_pw)
assert req('GET','/products',200,token=u)['content']==[]
cat=req('POST','/categories',201,{'name':'Electronique'},a)
cid=cat['id']
req('GET','/categories',200,token=u)
req('POST','/categories',403,{'name':'Forbidden'},m)
body={'name':'Smartphone','price':699.99,'categoryId':cid}
req('POST','/products',403,body,u)
prod=req('POST','/products',201,body,m);pid=prod['id']
req('DELETE',f'/products/{pid}',403,token=m)
req('PUT',f'/products/{pid}',200,{'name':'Smartphone Pro','price':799.99,'categoryId':cid},a)
o=req('POST','/orders',201,{'productIds':[pid,pid]},u)
oid=o['id'];assert o['username']=='alice' and o['items'][0]['quantity']==2
assert len(req('GET','/orders',200,token=u))==1
assert req('GET','/orders',200,token=v)==[]
req('GET',f'/orders/{oid}',403,token=v)
assert len(req('GET','/orders',200,token=m))==1
assert len(req('GET','/orders',200,token=a))==1
req('POST','/orders',403,{'productIds':[pid]},a)
req('DELETE',f'/orders/{oid}',403,token=u)
new=req('POST','/auth/refresh',200,token=u)['token']
assert new!=u
req('GET','/products',200,token=new)
req('DELETE',f'/orders/{oid}',204,token=a)
req('DELETE',f'/products/{pid}',204,token=a)
print('Tous les tests HTTP sont réussis.')
