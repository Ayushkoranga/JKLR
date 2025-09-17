import { diffWords } from "diff";

interface HighlightedWordsProps {
  oldText: string;
  newText: string;
  status: string;
}

const HighlightedWords = ({ oldText, newText, status }: HighlightedWordsProps) => {
  const diffs = diffWords(oldText || "", newText || "");

  //console.log(diffs)
  // Map each status to a highlight background color
  const statusColors: Record<string, string> = {
    JAMABANDI_EDITED: "#FF0000",
    JAMABANDI_REJECTED: "#96D99F",
    JAMABANDI_VERIFIED: "#9E7878",
    DEFAULT: "",
  };

  const highlightColor = statusColors[status] || statusColors.DEFAULT;

    if (status === "JAMABANDI_APPROVED" || status === "JAMABANDI_REJECTED") {
    return (
      <span style={{ direction: "rtl", textAlign: "right" }}>
        {newText}
      </span>
    );
  }

  return (
    <span style={{ direction: "rtl", textAlign: "right" }}>
      {diffs.map((part, i) => (
        <span
          key={i}
          className="relative inline-block"
          style={{
            backgroundColor: part.added ? highlightColor : "transparent",
            borderRadius: part.added ? "4px" : undefined,
            padding: part.added ? "0 3px" : undefined,
            textDecoration: part.removed ? "line-through" : undefined,
            color: part.removed ? "#FF0000" : "inherit", // gray out removed text
          }}
        >
          {part.value}

          {/* info bubble for added parts */}
          {part.added && (
            <span className="absolute -top-1.5 -right-2.5 group">
              <span className="w-4 h-4 flex items-center justify-center text-[10px] font-semibold text-white bg-blue-500 rounded-full shadow-md hover:bg-blue-600 transition-colors duration-200 cursor-pointer">
                i
              </span>
              <span className="absolute hidden group-hover:block bg-gray-800 text-white text-xs rounded py-1 px-2 whitespace-nowrap bottom-full right-0 mb-1 z-50">
                Edited
              </span>
            </span>
          )}
        </span>
      ))}
    </span>
  );
};

export default HighlightedWords;
