import json
G={'유치부','초등저','초등전','초등후'}
out=[];seen=set()
def put(x,src,fc,grades):
    k=(grades[0],x['question'])
    if k in seen: return
    seen.add(k); x=dict(x); x['source']=src; x['fact_check']=fc; x['grades']=grades
    x.pop('also_grades',None); out.append(x)
for f in ['kinder','low','early','late']:
    for x in json.load(open(f'/home/claude/kids/{f}.json',encoding='utf-8')):
        x.setdefault('read_aloud', x['grade'] in ('유치부','초등저')); put(x,'hand','claude_reviewed_v3',[x['grade']])
for x in json.load(open('/home/claude/facts/facts_questions.json',encoding='utf-8')):
    put(x,'fact_table','table_reviewed_v2',[x['grade']]+[g for g in x.get('also_grades',[]) if g!=x['grade']])
for x in json.load(open('/home/claude/low/facts_low.json',encoding='utf-8')):
    put(x,'fact_table','table_reviewed_v2',['초등저'])
for x in json.load(open('/home/claude/gen/generated_questions.json',encoding='utf-8')):
    if x['grade'] in G: put(x,'template','code_verified',[x['grade']])
json.dump(out,open('/home/claude/question_bank_kids_v2.json','w',encoding='utf-8'),ensure_ascii=False,indent=1)
from collections import Counter
print(len(out),Counter(x['source'] for x in out))
