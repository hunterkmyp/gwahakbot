# -*- coding: utf-8 -*-
import json, re, sys, collections
sys.path.insert(0, '.')
from areas import RULES, AREAS

KIND_AREA = {
 'animal_class':'4과02','animal_class_rev':'4과02','animal_birth':'4과02','animal_cover':'4과02','animal_habitat':'4과02',
 'not_insect':'4과02','is_insect':'4과02','diet':'4과02','diet_fwd':'4과02','legs':'4과02','move':'4과02','trait':'4과02',
 'sound_fwd':'생활','sound_rev':'생활','size':'탐구','size_order':'탐구',
 'food_part':'6과11','food_part_rev':'6과11','part_func':'6과11','part_func_rev':'6과11','dispersal':'4과03','dispersal_rev':'4과03',
 'float':'4과05','float_rev':'4과05','sink_rev':'4과05','magnet':'4과09','magnet_rev':'4과09','magnet_rev2':'4과09',
 'conduct':'6과15','conduct_rev':'6과15','conduct_rev2':'6과15','transparency':'6과02','dissolve':'6과03','dissolve_rev':'6과03','dissolve_rev2':'6과03',
 'season':'생활','weather_item':'생활','weather_item_rev':'생활','planet':'4과13','planet_fwd':'4과13',
 'body_fn':'6과04','body_rev':'6과04','nutrient':'생활','nutrient_rev':'생활','instrument':'탐구','instrument_rev':'탐구',
 'cycle':'4과04','obj_material':'4과05','habitat_env':'4과02','habitat_env_rev':'4과02','eats':'4과14','eaten_by':'4과14',
 'state':'4과05','state_rev':'4과05','change_term':'4과10','energy':'6과08','energy_rev':'6과08','energy_src':'6과08','energy_src_fwd':'6과08',
 'machine':'4과01','music':'4과07','light_src':'6과02','light_nosrc':'6과02','ocean':'4과06','not_ocean':'4과06','cont':'4과06','not_cont':'4과06',
 'rock':None,'rock_rev':None,'cause':None,'safe_ok':'탐구','safe_bad':'탐구','k_add':'탐구','k_sub':'탐구','tool_use':'탐구','tool_use_rev':'탐구',
 'plant_trait':'4과03',
}
TPL_AREA = {'speed':'6과10','time_from_speed':'6과10','distance_from_speed':'6과10','thunder_distance':'6과10','mean_three':'탐구','water_mass':'탐구',
            'temp_change':'탐구','stone_volume':'탐구','unit_conversion':'탐구','plant_growth':'4과04','spring_stretch':'4과01',
            'sugar_solution_mass':'6과03','germination_rate':'4과04'}
UNCERTAIN = {'4과03': '씨 퍼뜨리기는 4과03(식물의 생활)으로 두었으나 6과11일 수 있음', '6과08': '에너지 전환·자원 문항의 학년 위치 확인 필요', '생활': '교육과정 단원과 직접 연결되지 않는 생활 과학'}


def hit(k, t):
    if k.startswith('re:'):
        return re.search(k[3:], t) is not None
    return k in t


def by_rules(x):
    qa = x['question'] + ' ' + x['choices'][x['answer']]
    full = ' '.join([x['unit'], x['question'], x['choices'][x['answer']], x['explanation']])
    for area, kws in RULES:
        t = qa if area == '중등' else full
        if any(hit(k, t) for k in kws):
            return area
    return None


OVERRIDE_ID = {
 'kid_e_phy_0010':'4과09','kid_e_phy_0029':'4과01','kid_e_che_0002':'4과10','kid_e_che_0005':'4과10','kid_e_che_0006':'4과10',
 'kid_e_che_0015':'4과05','kid_e_bio_0015':'4과02','kid_e_bio_0016':'4과02','kid_e_che_0028':'4과10','kid_e_bio_0027':'4과02',
 'kid_e_ear_0027':'4과06','kid_e_che_0029':'4과10','kid_e_che_0030':'4과10','kid_e_che_0032':'4과05','kid_e_che_0037':'4과15',
 'kid_e_che_0039':'4과15','kid_e_che_0040':'4과15','kid_e_che_0047':'4과05','kid_e_che_0048':'4과10','kid_e_che_0053':'4과15',
 'kid_e_che_0059':'4과10','kid_e_ear_0048':'4과13','kid_e_ear_0052':'4과06','kid_e_ear_0056':'생활','kid_e_phy_0082':'4과15',
 'kid_e_che_0062':'4과10','kid_e_che_0072':'생활','kid_e_ear_0064':'4과11',
 'kid_l_bio_0009':'6과11','kid_l_ear_0013':'6과06','kid_l_phy_0028':'4과09','kid_l_phy_0034':'중등','kid_l_phy_0035':'중등',
 'kid_l_ear_0036':'4과13','kid_l_phy_0061':'중등','kid_l_bio_0046':'6과11','kid_l_bio_0051':'6과11','kid_l_ear_0047':'6과06',
 'kid_l_ear_0048':'6과06','kid_l_ear_0049':'6과06','kid_l_ear_0070':'6과07','kid_l_phy_0076':'6과07','kid_l_phy_0078':'4과07',
 'kid_l_bio_0066':'6과11','kid_l_bio_0080':'4과14','kid_l_ear_0071':'6과06','kid_l_che_0012':'4과15','kid_l_ear_0024':'중등',
}
MANUAL = {
 '메아리가 생기는 까닭은?':'4과07',
 '밤하늘에서 달이 반달 모양으로 보이는 까닭은?':'4과13',
 '행성과 항성의 차이로 알맞은 것은?':'4과13',
 '경사면을 이용해 무거운 물체를 올릴 때 경사가 완만할수록 힘은?':'4과01',
 '물질의 세 가지 상태가 아닌 것은?':'4과05',
 '바다의 짠맛은 무엇 때문일까요?':'4과06',
 '바닷물이 짠 까닭은?':'4과06',
 '사이다의 탄산이 잘 날아가지 않게 하려면?':'중등',
 '얼음이 든 컵에 온도계를 꽂고 시간에 따른 온도를 잰다. 얼음이 녹는 동안 온도는?':'중등',
 '추를 물속에 담그면 용수철저울의 눈금이 줄어드는 까닭은?':'중등',
 '별자리 판으로 오늘 밤 별자리를 찾으려면 가장 먼저 맞춰야 하는 것은?':'4과13',
 '별자리 판을 돌려서 오늘 밤 별자리를 찾으려면 먼저 무엇을 맞춰야 할까요?':'4과13',
 '소장에서 하는 주된 일은?':'중등',
 '지렁이가 흙에 묻힌 낙엽을 어떻게 하는지 관찰하면?':'4과14',
 '드라이아이스가 직접 기체로 변하는 현상은?':'중등',
 '딱딱한 책상에 귀를 대고 책상 반대쪽을 두드리면 소리가 잘 들리는 까닭은?':'4과07',
 '색깔 사인펜 잉크를 거름종이에 찍고 물에 담그면 일어나는 일은?':'중등',
 '바닷물을 가열해 나온 수증기를 차가운 접시에 모으면 접시에 모이는 물은?':'중등',
 '마그마가 식어서 굳은 암석은?':'4과11',
 '온실가스 중 대표적인 기체는?':'4과16',
 '곰이 겨울에 동면하는 까닭은?':'4과02',
 '물결을 만들면 물 위의 나뭇잎은 어떻게 움직일까요?':'중등',
 '슬링키(용수철 장난감)를 흔들면 에너지가 전달되는 모습은?':'중등',
 '막대자석 위에 종이를 올리고 철가루를 뿌리면 철가루가 만드는 모양은?':'4과09',
 '선인장이 사막에서 살 수 있는 까닭은?':'4과03',
 '빗으로 머리를 빗고 작은 종잇조각에 가져가면 어떻게 될까요?':'중등',
 '풍선을 털옷에 문질러 머리카락 가까이에 가져가면 어떻게 될까요?':'중등',
 '겨울철 옷을 벗을 때 따끔한 느낌이 드는 까닭은?':'중등',
 '젖은 모래, 자갈, 진흙을 투명 용기에 부어 쌓으면 위에 쌓이는 것은 보통?':'6과01',
 '투명 용기에 자갈, 모래, 진흙을 섞어 물을 붓고 흔든 뒤 가만히 두면 가장 위에 쌓이는 것은?':'6과01',
 '지구본에 손전등을 비추고 한 바퀴 돌리면 밝은 곳과 어두운 곳이 번갈아 나타나는 까닭은?':'6과12',
 '지구본에 손전등을 비추며 지구본을 돌리면 어두운 쪽은?':'6과12',
 '버터가 녹는 변화와 달걀이 익는 변화 중 새로운 물질이 생기는 변화는?':'6과14',
 '식물 세포에서 광합성이 일어나는 곳은?':'6과11',
 '식물도 호흡을 할까요?':'6과11',
 '고기압 중심 부근의 날씨는 대체로?':'6과06',
 '저기압 중심 부근의 날씨는 대체로?':'6과06',
 '몸속 노폐물을 걸러 내는 기관은?':'6과04',
 '적도에서 북극 쪽으로(위도가 높아질수록) 갈수록 기온은 보통 어떻게 될까요?':'6과13',
 '그림자의 길이를 한 해 동안 같은 시각에 재면 여름과 겨울 중 짧은 때는?':'6과13',
 '입을 크게 벌려 거울로 입 안을 볼 때 볼 수 있는 것은?':'생활',
 '철, 구리, 알루미늄의 공통된 성질은?':'6과07',
 '식빵을 눌러 구워 보면 단단하게 바뀌는 까닭은?':'6과14',
 '꽃의 향기와 색깔이 곤충을 불러오는 까닭은?':'6과11', '설탕을 가열하면 갈색이 되는 현상은 어떤 변화일까요?':'6과14',
 '따뜻한 우유에 식초를 한 방울 넣으면 어떻게 될까요?':'6과14', '구름 모양을 관찰하면 비가 올지 예상할 수 있을까요?':'6과06',
 '안개는 어떻게 생길까요?':'6과06', '운동한 뒤 땀이 나는 까닭은?':'6과04',
 '식물의 잎을 투명 컵으로 덮어 두면 컵 안쪽에 물방울이 맺히는 까닭은?':'6과11',
 '화석이 바다 생물 모양이라면 그 지역은 옛날에 어땠을까요?':'6과01', '맑은 날 낮 하늘이 파랗게 보이는 까닭으로 알맞은 것은?':'중등',
 '같은 크기의 상자에 솜과 돌을 담아 들어 보면 더 무거운 것은?':'4과01', '달팽이에게 상추와 돌을 놓아 주면 어디로 갈까요?':'4과02',
 '물 없이 키운 식물과 물을 준 식물을 비교하는 실험에서 같게 해야 하는 것은?':'4과04', '지렁이를 젖은 흙과 마른 흙에 두면 어디로 갈까요?':'4과02',
 '바닷물이 밀려오고 나가는 현상은?':'4과06', '같은 크기의 종이 두 장 중 한 장만 구겨서 같은 높이에서 떨어뜨리면 먼저 떨어지는 것은?':'4과01',
 '낙엽 속에서 사는 지렁이가 땅에 하는 좋은 일은?':'4과14', '사과를 잘라 두면 시간이 지나 색이 변하는 까닭은?':'생활',
 '소리가 퍼지지 않아 들리지 않는 곳은 어디일까요?':'4과07', '씨가 싹이 트는 데 꼭 필요한 조건은 무엇일까요?':'4과04',
 '풍선을 불어서 놓으면 풍선이 날아가는 까닭은?':'4과01', '화강암과 현무암 중 구멍이 많은 암석은?':'4과11',
 '밤하늘의 별이 반짝이는 것처럼 보이는 까닭은?':'4과13',
 '바람이 어느 쪽으로 부는지 알아보려면 어떤 것을 쓸까요?': '6과06', '양손의 손가락을 서로 비교하면 가장 긴 손가락은 보통?': '생활',
 '해가 뜨는 방향은 어느 쪽일까요?': '6과12', '우리 몸에서 가장 큰 기관은?': '6과04',
 '자신의 손바닥 크기를 연필로 본뜬 뒤 친구와 비교하면 알 수 있는 것은?': '생활', 'CD에 햇빛을 비추면 여러 색이 보이는 까닭은?': '6과02',
 '지구의 대기가 하는 일이 아닌 것은?': '4과06', '서로 다른 두 암석을 돋보기로 보며 알갱이 크기를 비교하면 알 수 있는 것은?': '4과11',
}


def classify(x):
    if x.get('area_hint'):
        return x['area_hint']
    if x['id'] in OVERRIDE_ID:
        return OVERRIDE_ID[x['id']]
    if x['question'] in MANUAL:
        return MANUAL[x['question']]
    if x['source'] == 'fact_table':
        k = x.get('kind')
        a = KIND_AREA.get(k, 'X')
        if k in ('rock', 'rock_rev'):
            ans = x['choices'][x['answer']]
            txt = x['question'] + ans
            a = '4과11' if '화성암' in txt else '6과01' if '퇴적암' in txt else '중등'
        elif k == 'cause':
            q = x['question']
            a = ('6과12' if '낮과 밤' in q else '6과13' if '계절' in q else '4과13' if '달의 모양' in q else '4과06' if '밀물' in q
                 else '6과02' if ('무지개' in q or '그림자' in q) else '4과07' if '소리' in q else '4과10')
        elif k == 'machine' and '도르래' in x['choices'][x['answer']]:
            a = '중등'
        return a
    if x['source'] == 'template':
        tid = x['id'].split('_', 2)[2].rsplit('_', 1)[0]
        return TPL_AREA.get(tid, 'X')
    # hand
    if x['subject'] == '탐구·측정':
        t = x['question'] + ' ' + x['choices'][x['answer']]
        if any(k in t for k in ['밀도', '계통 오차', '우연 오차', '시차', '조작 변인', '통제 변인', '종속 변인']):
            return '중등'
        if '속력' in t or 'm/s' in t or 'km/h' in t:
            return '6과10'
        return '탐구'
    return by_rules(x)


def band(a, cur):
    if a is None or a == 'X':
        return cur
    if a.startswith('4과'):
        return '초등전'
    if a.startswith('6과'):
        return '초등후'
    if a == '중등':
        return '중등후보'
    return cur  # 탐구, 생활: 그대로


if __name__ == '__main__':
    d = json.load(open('/home/claude/question_bank_kids_v2.json', encoding='utf-8'))
    moves = collections.Counter(); changed = []; none = []
    for x in d:
        g0 = x['grades'][0]
        if g0 == '유치부':
            x['achievement_area'] = '누리과정(자연탐구)'
            continue
        if g0 == '초등저':
            x['achievement_area'] = x.get('area_hint') or '탐구'
            continue
        a = classify(x)
        x['achievement_area'] = a
        if a in (None, 'X'):
            none.append(x)
        nb = band(a, g0)
        old = '+'.join(x['grades'])
        if a in ('탐구', '생활', None, 'X'):
            new_grades = x['grades']
        else:
            new_grades = [nb]
        if '+'.join(new_grades) != old:
            changed.append((x, old, '+'.join(new_grades)))
        x['grades_new'] = new_grades
        moves[(old, '+'.join(new_grades))] += 1
    print('미분류', len(none))
    for x in none: print('  ?', x['source'], x.get('kind'), x['unit'], '|', x['question'])
    for k, v in sorted(moves.items()): print(k, v)
    json.dump(d, open('classified.json', 'w', encoding='utf-8'), ensure_ascii=False)
    with open('changed_hand.txt', 'w', encoding='utf-8') as f:
        for x, o, n in changed:
            if x['source'] == 'hand':
                f.write(f"{x['id']}|{o}→{n}|{x['achievement_area']} {AREAS.get(x['achievement_area'],'')}|{x['question']}|✔{x['choices'][x['answer']]}\n")
    print('손으로 쓴 문항 중 이동', sum(1 for c in changed if c[0]['source'] == 'hand'))
