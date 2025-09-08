import { diffWords } from "diff";

const HighlightedWords = ({ oldText, newText }: { oldText: string; newText: string }) => {
  const diffs = diffWords(oldText || "", newText || "");

  return (
    <span style={{ direction: "rtl", textAlign: "right" }}>
      {diffs
        .filter((part) => !part.removed) // ignore removed (old) parts
        .map((part, i) => (
          <span
            key={i}
            style={{
              backgroundColor: part.added ? "#FF0000" : "transparent", // ✅ highlight only new substring
            }}
          >
            {part.value}
          </span>
        ))}
    </span>
  );
};


export default HighlightedWords;