import { diffWords } from "diff";

interface HighlightedWordsProps {
  oldText: string;
  newText: string;
  status: string;
}

const HighlightedWords = ({ oldText, newText, status }: HighlightedWordsProps) => {
  const diffs = diffWords(oldText || "", newText || "");

  // Map each status to a highlight background color
  const statusColors: Record<string, string> = {
    JAMABANDI_EDITED: "#FF0000", 
    JAMABANDI_APPROVED: "#96D99F", 
    JAMABANDI_REJECTED: "#96D99F",   
    JAMABANDI_VERIFIED: "#9E7878",   
     
  };

  const highlightColor = statusColors[status] || statusColors.DEFAULT;

  return (
    <span style={{ direction: "rtl", textAlign: "right" }}>
      {diffs
        .filter((part) => !part.removed) // ignore removed parts
        .map((part, i) => (
          <span
            key={i}
            style={{
              backgroundColor: part.added ? highlightColor : "transparent",
              borderRadius: part.added ? "4px" : undefined,
              padding: part.added ? "0 3px" : undefined,
            }}
          >
            {part.value}
          </span>
        ))}
    </span>
  );
};

export default HighlightedWords;
