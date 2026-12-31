#!/usr/bin/env python3
"""
tools/write_grammar_mistakes.py
Fills the commonMistake field for every grammar pattern in grammar.json.
All text is original author wording; reviewed = false.
Run from the project root:
    python3 tools/write_grammar_mistakes.py
"""
import json, pathlib

ASSET = pathlib.Path("app/src/main/assets/grammar.json")

MISTAKES = {
    "grammar-wa":
        "Using が where は is needed to mark the topic. "
        "Example: ×「田中さんが先生です（as an introduction topic）」→ ○「田中さんは先生です」.",
    "grammar-ga-subject":
        "Replacing が with は in sentences where the subject is new information or follows a question word. "
        "×「誰は来ましたか」→ ○「誰が来ましたか」.",
    "grammar-o":
        "Dropping を after a direct object, especially with motion verbs. "
        "×「公園走りました」→ ○「公園を走りました」.",
    "grammar-ni-time":
        "Adding に after 'today', 'tomorrow', 'this week' and similar relative time words, which never take に. "
        "×「今日に会います」→ ○「今日会います」.",
    "grammar-ni-destination":
        "Using で instead of に with 行く, 来る and 帰る. "
        "×「学校で行きます」→ ○「学校に行きます」.",
    "grammar-ni-location":
        "Using で with ある or いる when simply stating where something is (not an action). "
        "×「本が机の上であります」→ ○「本が机の上にあります」.",
    "grammar-ni-indirect-object":
        "Using を for the recipient of giving verbs instead of に. "
        "×「友だちをプレゼントをあげました」→ ○「友だちにプレゼントをあげました」.",
    "grammar-ni-frequency":
        "Placing に before the period instead of after it. "
        "×「に週二回」→ ○「週に二回」.",
    "grammar-e":
        "Using に instead of へ when direction, not arrival, is emphasised (and vice versa). "
        "Both are usually acceptable, but mixing up the nuance is a common error.",
    "grammar-de-place":
        "Using に for the place of an action instead of で. "
        "×「図書館に勉強します」→ ○「図書館で勉強します」.",
    "grammar-de-means":
        "Using に instead of で with vehicles or tools. "
        "×「電車に来ました」→ ○「電車で来ました」.",
    "grammar-to-and":
        "Using と to list items when the list is non-exhaustive (use や instead). "
        "×「りんごとバナナなど」→ ○「りんごやバナナなど」.",
    "grammar-to-with":
        "Omitting と when describing who you did something with. "
        "×「友だち映画を見ました」→ ○「友だちと映画を見ました」.",
    "grammar-ya":
        "Using や to list all items in a complete, closed set (use と for complete lists). "
        "×「月曜日や火曜日に授業があります（if those are the only two days）」→ ○「月曜日と火曜日に授業があります」.",
    "grammar-ka-or":
        "Putting か between sentences instead of between nouns when expressing a choice. "
        "×「コーヒーか飲みますか」→ ○「コーヒーかお茶を飲みますか」.",
    "grammar-mo":
        "Using も where it replaces a particle but then keeping the original particle too. "
        "×「私はも行きます」→ ○「私も行きます」.",
    "grammar-no":
        "Using の to link two nouns when the second is not modified by the first. "
        "×「これは私の好きです」→ ○「これは私の好きな本です」.",
    "grammar-kara-from":
        "Using まで without a corresponding から, or reversing the order. "
        "Always pair them as から…まで, not まで…から.",
    "grammar-made":
        "Confusing まで (until / up to) with まで に (by a deadline). "
        "×「五時まで終わります」→ ○「五時までに終わります」.",
    "grammar-ka-question":
        "Adding a question mark after か in formal writing. "
        "In formal Japanese 〜か ends the sentence with 。 not ?.",
    "grammar-ne":
        "Ending a sentence with ね when telling the listener something they definitely don't know (use よ instead).",
    "grammar-yo":
        "Ending a sentence with よ when seeking agreement from the listener (use ね instead).",
    "grammar-yori":
        "Putting より after the item being described as better/worse rather than after the standard. "
        "×「猫はより好きです」→ ○「犬より猫が好きです」.",
    "grammar-no-hou-ga-yori":
        "Dropping が after the 〜の方 noun. "
        "×「電車の方より速い」→ ○「電車の方がバスより速い」.",
    "grammar-to-to-dochira-ga":
        "Responding to a どちら question with the topic particle は instead of が. "
        "×「電車は速いです」→ ○「電車の方が速いです」.",
    "grammar-no-naka-de-ga-ichiban":
        "Using 一番 without a scope phrase, making the comparison vague. "
        "Always state the group: 「スポーツの中でサッカーが一番好きです」.",
    "grammar-desu":
        "Adding です directly after an い-adjective without removing the final い. "
        "×「高いいです」→ ○「高いです」 (い stays; just add です).",
    "grammar-da":
        "Using だ directly after an い-adjective. "
        "×「おいしいだ」→ ○「おいしい」 (plain) or 「おいしいです」 (polite).",
    "grammar-de-wa-arimasen-ja-nai":
        "Applying ではありません to an い-adjective ending. "
        "×「高いではありません」→ ○「高くありません」.",
    "grammar-deshita":
        "Using でした as the past form of い-adjectives. "
        "×「昨日は寒いでした」→ ○「昨日は寒かったです」.",
    "grammar-masu":
        "Forgetting to change the verb stem when attaching ます. "
        "×「飲むます」→ ○「飲みます」.",
    "grammar-masen":
        "Using ではありません instead of ません to negate a verb. "
        "×「食べではありません」→ ○「食べません」.",
    "grammar-mashita":
        "Using ました for the negative past (use ませんでした instead). "
        "×「行きました (meaning 'didn't go')」→ ○「行きませんでした」.",
    "grammar-masen-deshita":
        "Using ませんでした after a noun or adjective instead of ではありませんでした. "
        "×「学生ませんでした」→ ○「学生ではありませんでした」.",
    "grammar-nai":
        "Applying う-verb conjugation rules to る-verbs. "
        "×「食べらない」→ ○「食べない」; 食べる is a る-verb so simply remove る and add ない.",
    "grammar-ta":
        "Forming the た-form by just replacing ます with た instead of using the て-form pattern. "
        "×「飲みた」→ ○「飲んだ」.",
    "grammar-mashou":
        "Using ましょう when giving a mild suggestion the listener can refuse (use ませんか for invitations). "
        "ましょう assumes agreement; ませんか leaves the choice open.",
    "grammar-mashou-ka":
        "Confusing 〜ましょうか (shall I / shall we) with 〜ますか (simple question). "
        "×「手伝いますか？（offering help）」→ ○「手伝いましょうか？」.",
    "grammar-masen-ka":
        "Using ましょう where ませんか is more natural for a gentle invitation. "
        "ましょう is a joint decision; ませんか is an open invitation.",
    "grammar-tai":
        "Using を with the object of 〜たい as if it were a noun of desire (が and を are both acceptable, but inconsistency causes errors). "
        "×「水をほしいです（for a noun）」→ ○「水がほしいです」.",
    "grammar-ga-hoshii":
        "Using 〜がほしい for actions. "
        "×「食べたいがほしい」→ ○「食べたい」 (use 〜たい for action desires).",
    "grammar-o-kudasai":
        "Dropping を between the item and ください. "
        "×「水ください」is casual; in polite contexts say 「水をください」.",
    "grammar-te-kudasai":
        "Using the dictionary form instead of the て-form before ください. "
        "×「食べるください」→ ○「食べてください」.",
    "grammar-naide-kudasai":
        "Using て-form + ください to make a prohibition instead of ないでください. "
        "×「食べてください（meaning 'please don't eat')」→ ○「食べないでください」.",
    "grammar-te-mo-ii":
        "Using the dictionary form instead of the て-form before もいい. "
        "×「食べるもいい」→ ○「食べてもいい」.",
    "grammar-te-wa-ikenai":
        "Using the て-form of the wrong verb group. "
        "Review て-form conjugation: く→いて, ぐ→いで, む/ぬ/ぶ→んで, etc.",
    "grammar-nakereba-naranai-nakute-wa-ikenai":
        "Using the negative て-form (〜なくて) where the ない-conditional (〜なければ) is required. "
        "×「食べなくてならない」→ ○「食べなければならない」.",
    "grammar-nakute-mo-ii":
        "Confusing 〜なくてもいい (don't have to) with 〜てもいい (it's OK to). "
        "Make sure the ない is present to express lack of obligation.",
    "grammar-te-iru":
        "Using the ます-form where the て-form is needed before いる. "
        "×「食べますいる」→ ○「食べている」.",
    "grammar-te":
        "Using the て-form of one verb then switching tense mid-sentence. "
        "The tense of the whole sentence is set by the final verb only.",
    "grammar-te-kara":
        "Using まえに where てから is needed (or vice versa). "
        "てから = after doing A, do B; まえに = before doing B, do A.",
    "grammar-tari-tari-suru":
        "Listing only one action with たり instead of pairing two (or more). "
        "×「食べたりした」(single action)→ ○「食べたり飲んだりした」.",
    "grammar-ta-koto-ga-aru":
        "Using ている instead of たことがある to talk about life experience. "
        "×「日本に行っています（experience）」→ ○「日本に行ったことがあります」.",
    "grammar-mae-ni":
        "Using the た-form before まえに instead of the dictionary form. "
        "×「食べたまえに歯を磨きます」→ ○「食べるまえに歯を磨きます」.",
    "grammar-ato-de":
        "Using the dictionary form before あとで instead of the た-form. "
        "×「食べるあとで休みます」→ ○「食べたあとで休みます」.",
    "grammar-nagara":
        "Using the dictionary form instead of the verb stem before ながら. "
        "×「食べるながら」→ ○「食べながら」.",
    "grammar-ni-iku":
        "Using the ます-form plus に instead of the verb stem before に行く. "
        "×「食べますに行く」→ ○「食べに行く」.",
    "grammar-ga-suki-ga-kirai":
        "Using を instead of が with 好き and 嫌い. "
        "×「音楽を好きです」→ ○「音楽が好きです」.",
    "grammar-ga-jouzu-ga-heta":
        "Using は or を instead of が with 上手 and 下手. "
        "×「料理は上手です」→ ○「料理が上手です」.",
    "grammar-ga-aru-ga-iru":
        "Using ある for a person or animal, or いる for an inanimate object. "
        "×「犬があります」→ ○「犬がいます」.",
    "grammar-kara-reason":
        "Reversing the order and placing the reason after the result. "
        "×「遅れました、電車が遅れたから」→ ○「電車が遅れたから遅れました」.",
    "grammar-ga-but":
        "Confusing が (but) with けど or でも. All express contrast, but が is more formal and cannot start a sentence.",
    "grammar-deshou":
        "Using でしょう for strong certainty (use です instead). "
        "でしょう expresses conjecture; for facts, use です.",
    "grammar-ku-naru-ni-naru":
        "Using になる with い-adjectives (use くなる instead). "
        "×「寒くなります (correct) vs 寒いになります (wrong)」→ ○「寒くなります」.",
    "grammar-ni-suru":
        "Confusing にする (decide on / make it) with になる (become). "
        "×「大きくにします」→ ○「大きくします」 (make it bigger).",
    "grammar-mada-te-inai":
        "Using ません (plain negative present) where まだ〜ていない is needed to show something hasn't happened yet. "
        "×「まだ食べません」→ ○「まだ食べていません」.",
    "grammar-mou-ta":
        "Using まだ〜ていない where もう〜た is needed. "
        "もう〜た = already done; まだ〜ていない = not yet done.",
    "grammar-amari-nai":
        "Using あまり with a positive (affirmative) verb. "
        "×「あまり好きです」→ ○「あまり好きじゃないです」.",
    "grammar-zenzen-nai":
        "Using 全然 with an affirmative form. "
        "×「全然大丈夫です（meaning 'not at all OK')」→ ○「全然大丈夫じゃないです」.",
    "grammar-dake":
        "Using しか where だけ is needed in an affirmative sentence. "
        "だけ = only (affirmative or negative); しか must always be followed by a negative.",
    "grammar-kurai-gurai":
        "Using ごろ for durations or amounts instead of くらい. "
        "ごろ marks a point in time; くらい marks an amount or duration.",
    "grammar-goro":
        "Using くらい for a point in time instead of ごろ. "
        "×「三時くらいに来ます（at approximately three）」→ ○「三時ごろに来ます」.",
    "grammar-nani-mo-nai-dare-mo-nai":
        "Using 何も with an affirmative verb when expressing 'nothing'. "
        "×「何もあります」→ ○「何もありません」.",
    "grammar-nani-ka-dare-ka-doko-ka":
        "Using か after a question word in a question (this creates a 'some-' word, not a question). "
        "×「何か食べましたか (fine)」vs using 何か where 何 is intended in a direct question.",
    "grammar-kore-sore-are-dore":
        "Choosing the wrong ko-so-a-do series word based on distance. "
        "こ = near me, そ = near you, あ = far from both.",
    "grammar-kono-sono-ano-dono":
        "Using これ / それ / あれ as noun modifiers instead of この / その / あの. "
        "×「これ本」→ ○「この本」.",
    "grammar-koko-soko-asoko-doko":
        "Confusing ここ (here, near me), そこ (there, near you) and あそこ (over there). "
        "Apply the same ko-so-a-do logic as the demonstratives.",
    "grammar-ku-nai-katta-ku-nakatta":
        "Using でした to form the negative or past of い-adjectives instead of the くない / かった / くなかった forms. "
        "×「高いじゃないです」→ ○「高くないです」.",
    "grammar-na-na-adjective":
        "Adding な before a な-adjective at the end of a sentence (な is only used before a noun). "
        "×「部屋は静かなです」→ ○「部屋は静かです」.",
    "grammar-kute-de":
        "Using 〜て (い-adj) form for a な-adjective, or vice versa. "
        "い-adj: 高くて; な-adj: 有名で.",
    "grammar-to-iu-named":
        "Using は or が to introduce a name or term instead of 〜という. "
        "×「『さくら』は学校の名前です（introducing an unfamiliar name）」→ ○「『さくら』という学校の名前です」.",
}

items = json.loads(ASSET.read_text())
missing = []
updated = 0
for item in items:
    text = MISTAKES.get(item["id"], "")
    if text:
        item["commonMistake"] = text
        updated += 1
    else:
        missing.append(item["id"])

ASSET.write_text(json.dumps(items, ensure_ascii=False, indent=2))
print(f"Updated {updated}/{len(items)} items.")
if missing:
    print("No mistake written for:", missing)
