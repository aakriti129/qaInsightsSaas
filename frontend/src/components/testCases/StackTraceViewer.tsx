interface Props {
  stackTrace: string | null;
  errorMessage: string | null;
  onClose: () => void;
}

export default function StackTraceViewer({ stackTrace, errorMessage, onClose }: Props) {
  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-xl max-w-3xl w-full max-h-[80vh] flex flex-col">
        <div className="flex items-center justify-between px-6 py-4 border-b">
          <h3 className="font-semibold text-gray-800">Error Details</h3>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600 text-xl">&times;</button>
        </div>

        <div className="p-6 overflow-auto flex-1 space-y-4">
          {errorMessage && (
            <div>
              <p className="text-sm font-medium text-gray-500 mb-1">Error Message</p>
              <p className="text-sm text-red-700 bg-red-50 p-3 rounded-lg">{errorMessage}</p>
            </div>
          )}

          {stackTrace && (
            <div>
              <p className="text-sm font-medium text-gray-500 mb-1">Stack Trace</p>
              <pre className="text-xs bg-gray-900 text-gray-100 p-4 rounded-lg overflow-auto whitespace-pre-wrap">
                {stackTrace}
              </pre>
            </div>
          )}

          {!errorMessage && !stackTrace && (
            <p className="text-gray-400 text-center py-8">No error details available</p>
          )}
        </div>
      </div>
    </div>
  );
}
